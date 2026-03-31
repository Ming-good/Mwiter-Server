package org.ming.mwiter.batch.naver.task

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import com.pgvector.PGvector
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import org.ming.mwiter.api.common.util.DateUtil
import org.ming.mwiter.api.common.util.ai.ProptCont
import org.ming.mwiter.api.common.util.ai.gemini.GeminiEmbedApi
import org.ming.mwiter.api.common.util.ai.gemini.GeminidApi
import org.ming.mwiter.api.common.util.log
import org.ming.mwiter.api.common.util.today
import org.ming.mwiter.batch.repository.dao.KeywordJdbcTemplate
import org.ming.mwiter.batch.repository.dao.TagJdbcTemplate
import org.ming.mwiter.batch.repository.dto.KeywordDto
import org.ming.mwiter.batch.repository.dto.TagDto
import org.ming.mwiter.batch.repository.entity.KeywordEntity
import org.springframework.batch.core.StepContribution
import org.springframework.batch.core.scope.context.ChunkContext
import org.springframework.batch.core.step.tasklet.Tasklet
import org.springframework.batch.repeat.RepeatStatus

class TagCollectorTasklet(
    val tagJdbcTemplate: TagJdbcTemplate,
    val keywordJdbcTemplate: KeywordJdbcTemplate,
    val geminidApi: GeminidApi,
    val geminiEmbedApi: GeminiEmbedApi,
    val objectMapper: ObjectMapper
): Tasklet{
    private val log = log()

    override fun execute(
        contribution: StepContribution,
        chunkContext: ChunkContext
    ): RepeatStatus = runBlocking(Dispatchers.IO){
        val tagList = tagJdbcTemplate.selectTagList()
        val tagNames = tagList!!.map{it.tagNm}.joinToString(",")
        var cleanJson = geminidApi.generate(tagNames, ProptCont.GEMININI_DAILY_KEYWORD)
            .trim()
            .removePrefix("```json")
            .removeSuffix("```")
            .trim()
            .ifEmpty {
                log.info("키워드 생성 실패")
                return@runBlocking RepeatStatus.FINISHED
            }


        val keywords:List<KeywordDto> = objectMapper.readValue(cleanJson)
        val tagMap = tagList.associateBy { it.tagNm }

        val keywordEntities = generateKeywordEntity(keywords, tagMap).awaitAll()

        val filteredEntities = keywordEntities.map { entity ->
            async(Dispatchers.IO) {
                entity.keywordVector?.let { vector ->
                    entity.takeIf { keywordJdbcTemplate.countSimilar(vector) == 0L }
                }
            }
        }.awaitAll().filterNotNull()
        keywordJdbcTemplate.insertBatchKeyword(filteredEntities)

        val jobContext = chunkContext.stepContext.stepExecution.jobExecution.executionContext
        jobContext.put("tagAndKeywords", cleanJson)
        jobContext.put("tagList", objectMapper.writeValueAsString(tagList))

        RepeatStatus.FINISHED
    }

    suspend fun generateKeywordEntity(
        keywords:List<KeywordDto>,
        tagMap:Map<String?, TagDto>
    ) = coroutineScope {
        val semaphore = Semaphore(5)
        keywords.flatMap { keywordDto ->
            keywordDto.keyword.map { keyword ->
                async(Dispatchers.IO) {
                    semaphore.withPermit {
                        val keywordVector = geminiEmbedApi.generate(keyword, ProptCont.GEMININI_EMBEDED)
                            .let(::PGvector)

                        return@async KeywordEntity(
                            keyword = keyword,
                            keywordVector = keywordVector,
                            tagNo = tagMap[keywordDto.tag]?.tagNo,
                            regDt = today().todayDtTm()
                        )
                    }
                }
            }
        }
    }
}