package org.ming.mwiter.batch.repository.dao

import com.pgvector.PGvector
import org.ming.mwiter.batch.repository.dto.HashTagDto
import org.ming.mwiter.batch.repository.entity.KeywordEntity
import org.springframework.jdbc.core.DataClassRowMapper
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate
import org.springframework.jdbc.core.namedparam.SqlParameterSourceUtils
import org.springframework.stereotype.Repository

@Repository
class KeywordJdbcTemplate (
    private val jdbcTemplate: NamedParameterJdbcTemplate
) {
    fun insertBatchKeyword(keywordList: List<KeywordEntity>) {
        val batchParam = SqlParameterSourceUtils.createBatch(keywordList)
        val sql = """
            INSERT INTO keyword_tb(key_no, keyword, keyword_vector, reg_dt, tag_no)
            VALUES (nextval('keyword_tb_seq'), :keyword, :keywordVector, :regDt, :tagNo)
            ON CONFLICT (keyword) DO NOTHING
        """.trimIndent()

        jdbcTemplate.batchUpdate(sql, batchParam)
    }

    fun countSimilar(
        vector: PGvector,
        threshold: Double = 0.1
    ):Long {
        val sql = """
            SELECT count(*) FROM keyword_tb b
            WHERE b.keyword_vector <=> :vector< :threshold
        """.trimIndent()

        return jdbcTemplate.queryForObject(sql, mapOf("vector" to vector, "threshold" to threshold), Long::class.java)?:0L
    }

    fun selectTop3HashTag(
        vector: PGvector,
        threshold: Double = 0.35
    ): HashTagDto? {
        val sql = """
         WITH top3_key_centroid AS (
            select k.keyword, k.keyword_vector
            from keyword_tb k
            where (k.keyword_vector <=> :vector ) < :threshold
            order by (k.keyword_vector <=> :vector) asc
            limit 3
        )
        select 
            String_AGG('#' || keyword, ', ' ) as hashTag, 
            avg(keyword_vector)::text as avgTop3KeywordVector
        from top3_key_centroid
     """.trimIndent()
        return jdbcTemplate.queryForObject(sql, mapOf("vector" to vector, "threshold" to threshold), DataClassRowMapper(HashTagDto::class.java))
    }
}