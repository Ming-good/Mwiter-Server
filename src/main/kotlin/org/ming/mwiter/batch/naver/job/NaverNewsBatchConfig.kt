package org.ming.mwiter.batch.naver.job

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import com.pgvector.PGvector
import graphql.schema.AsyncDataFetcher.async
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.reactor.awaitSingle
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import org.ming.mwiter.api.common.util.CrawlerUtil
import org.ming.mwiter.api.common.util.ai.ProptCont
import org.ming.mwiter.api.common.util.ai.gemini.GeminiEmbedApi
import org.ming.mwiter.api.common.util.ai.gemini.GeminidApi
import org.ming.mwiter.api.common.util.log
import org.ming.mwiter.api.common.util.news.NaverApiClient
import org.ming.mwiter.batch.naver.dto.NaverNewsItem
import org.ming.mwiter.batch.naver.partition.KeywordPartitoner
import org.ming.mwiter.batch.naver.task.TagCollectorTasklet
import org.ming.mwiter.batch.repository.dao.BoardJdbcTemplate
import org.ming.mwiter.batch.repository.dao.KeywordJdbcTemplate
import org.ming.mwiter.batch.repository.dao.TagJdbcTemplate
import org.ming.mwiter.batch.repository.dto.KeywordDto
import org.ming.mwiter.batch.repository.dto.TagDto
import org.ming.mwiter.batch.repository.entity.BoardEntity
import org.ming.mwiter.batch.repository.entity.KeywordEntity
import org.springframework.batch.core.Job
import org.springframework.batch.core.Step
import org.springframework.batch.core.configuration.annotation.StepScope
import org.springframework.batch.core.job.builder.JobBuilder
import org.springframework.batch.core.launch.support.RunIdIncrementer
import org.springframework.batch.core.repository.JobRepository
import org.springframework.batch.core.step.builder.StepBuilder
import org.springframework.batch.item.ItemProcessor
import org.springframework.batch.item.ItemWriter
import org.springframework.batch.item.support.ListItemReader
import org.springframework.beans.factory.annotation.Value
import org.springframework.cglib.proxy.Dispatcher
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.core.task.TaskExecutor
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor
import org.springframework.transaction.PlatformTransactionManager


@Configuration
class NaverNewsBatchConfig(
    private val jobRepository: JobRepository,
    private val boardJdbcTemplate: BoardJdbcTemplate,
    private val tagJdbcTemplate: TagJdbcTemplate,
    private val keywordJdbcTemplate: KeywordJdbcTemplate,
    private val transactionManager: PlatformTransactionManager,

    private val geminidApi: GeminidApi,
    private val geminiEmbedApi: GeminiEmbedApi,
    private val naverApiClient: NaverApiClient,

    private val mapper: ObjectMapper,

    private val partitoner: KeywordPartitoner

) {
    private val log = log()
    @Bean
    fun naverNewsCollectJob(): Job {
        return JobBuilder("naverNewsCollectJob", jobRepository)
            .start(tagCollectStep())
            .next(naverNewsManagerStep())
            .incrementer(RunIdIncrementer())
            .build()
    }

    @Bean
    fun tagCollectStep(): Step = StepBuilder("tagCollectStep", jobRepository)
        .tasklet(TagCollectorTasklet(tagJdbcTemplate, keywordJdbcTemplate,geminidApi, geminiEmbedApi,mapper), transactionManager)
        .build()

    @Bean
    fun naverNewsManagerStep(): Step {
        return StepBuilder("naverNewsManagerStep", jobRepository)
            .partitioner("naverWorkerStep", partitoner)
            .step(naverNewsWorkerStep())
            .taskExecutor(threadExecutor5())
            .gridSize(5)
            .build()
    }

    @Bean
    fun naverNewsWorkerStep(): Step {
        return StepBuilder("naverNewsWorkerStep", jobRepository)
            .chunk<KeywordEntity, List<BoardEntity>>(10, transactionManager)
            .reader(naverNewsItemReader(null, null))
            .processor(naverNewsItemProcessor())
            .writer(naverNewsItemWriter())
            .build()
    }

    @Bean
    @StepScope
    fun naverNewsItemReader(
        @Value("#{stepExecutionContext['keywords']}") keywords:String?,
        @Value("#{jobExecutionContext['tagList']}") tagList:String?
    ): ListItemReader<KeywordEntity> {
        val keywordDto:KeywordDto = mapper.readValue(content = keywords!!)
        val tags:List<TagDto> = mapper.readValue(content = tagList!!)

        val tagMap = tags.associateBy { it.tagNm }

        val keywordEntityList = keywordDto.keyword.map { ke ->
            KeywordEntity(
                keyword = ke,
                tagNo = tagMap[keywordDto.tag]?.tagNo,
            )
        }
        return ListItemReader(keywordEntityList)
    }

    @Bean
    @StepScope
    fun naverNewsItemProcessor(): ItemProcessor<KeywordEntity, List<BoardEntity>> {
        return ItemProcessor { k ->
            runBlocking(Dispatchers.IO){
                val response = naverApiClient.getNaverNewsList(k.keyword!!, 20)
                    .awaitSingle()


                val semaphore = Semaphore(5)

                response.map { item ->
                    async {
                        semaphore.withPermit {
                            try {
                                generateNaverContet(item, k.tagNo!!)
                            } catch (e: Exception) {
                                log.error("뉴스 처리 실패: ${item.title}", e)
                                null
                            }
                        }
                    }
                }.awaitAll().filterNotNull()
            }
        }
    }

    @Bean
    @StepScope
    fun naverNewsItemWriter(): ItemWriter<List<BoardEntity>> {
        return ItemWriter { chnk ->
            boardJdbcTemplate.insertBatchBoard(chnk.items.flatten())
        }
    }

    @Bean
    fun threadExecutor5(): TaskExecutor {
        val executor = ThreadPoolTaskExecutor()
        executor.setCorePoolSize(5)
        executor.setMaxPoolSize(5)
        executor.setWaitForTasksToCompleteOnShutdown(true)
        executor.setAwaitTerminationSeconds(30)
        executor.setThreadNamePrefix("NAVER NEWS PARALLEL-")
        executor.setAllowCoreThreadTimeOut(true)
        executor.initialize()
        return executor
    }
    suspend fun generateNaverContet(item: NaverNewsItem, tagNo: Long):BoardEntity?{

        val context = "${item.title} ${item.description}"
        val boardVector = geminiEmbedApi.generate(context, ProptCont.GEMININI_EMBEDED)
            .let(::PGvector)
            .takeIf{boardJdbcTemplate.countSimilar(it) == 0L}
            ?: return null.also {
                log.info("[generateNaverContet] 중복 이슈 스킵: ${item.title}")
            }

        val findByKeywordVector = keywordJdbcTemplate.selectTop3HashTag(boardVector)
            ?.takeIf { !it.hashTag.isNullOrBlank() }
            ?:  return null.also {
                log.info("키워드 미존재 이슈 스킵: ${item.title}")
            }

        val thumbnailUrl = CrawlerUtil.getThumbnailUrl(item.originallink, 1500)

        return BoardEntity(
            title = item.title,
            description = item.description,
            originallink = item.originallink,
            thumbnaillink = thumbnailUrl,
            boardVector = boardVector,
            tagNo = tagNo,
            hashTags = findByKeywordVector.hashTag,
            hashTagVector = PGvector(findByKeywordVector.avgTop3KeywordVector),
            regDt = item.pubTimeStamp
        )
    }
}
