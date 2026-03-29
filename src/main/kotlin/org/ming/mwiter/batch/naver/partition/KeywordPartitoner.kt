package org.ming.mwiter.batch.naver.partition

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import org.ming.mwiter.api.common.util.log
import org.ming.mwiter.batch.repository.dto.KeywordDto
import org.springframework.batch.core.configuration.annotation.JobScope
import org.springframework.batch.core.partition.support.Partitioner
import org.springframework.batch.item.ExecutionContext
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component

@JobScope
@Component
class KeywordPartitoner(
    @Value("#{jobExecutionContext['tagAndKeywords']}")
    private val tagAndKeywords: String,
    private val objectMapper: ObjectMapper
): Partitioner {
    private val log = log()
    override fun partition(gridSize: Int): Map<String?, ExecutionContext?> {

        log.info("파티션 나누기")
        val tagAndKeywordsList:List<KeywordDto> = objectMapper.readValue(content = tagAndKeywords)

        val result: MutableMap<String?, ExecutionContext?> = mutableMapOf()
        tagAndKeywordsList.forEachIndexed { index, dtos ->
                var context = ExecutionContext()
                context.put("keywords", objectMapper.writeValueAsString(dtos))
                result["partition$index"] = context
            }
        return result
    }
}