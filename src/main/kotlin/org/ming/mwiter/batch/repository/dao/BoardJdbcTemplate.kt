package org.ming.mwiter.batch.repository.dao

import com.pgvector.PGvector
import org.ming.mwiter.batch.repository.entity.BoardEntity
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate
import org.springframework.jdbc.core.namedparam.SqlParameterSourceUtils
import org.springframework.stereotype.Repository

@Repository
class BoardJdbcTemplate(
    private val jdbcTemplate: NamedParameterJdbcTemplate
) {
    fun insertBatchBoard(boardList:List<BoardEntity>) {
        val batchBoard = SqlParameterSourceUtils.createBatch(boardList)
        val sql = """
            INSERT INTO board_tb(board_no, title, description, originallink, thumbnaillink, board_vector, hash_tags, hash_tag_vector, reg_dt, tag_no)
            VALUES (nextval('board_tb_seq'), :title, :description, :originallink, :thumbnaillink, :boardVector, :hashTags, :hashTagVector, :regDt ,:tagNo)
            ON CONFLICT (md5(title)) DO NOTHING
        """.trimIndent()
        jdbcTemplate.batchUpdate(sql, batchBoard)
    }

    fun countSimilar(
        vector: PGvector,
        threshold: Double = 0.1
    ):Long {
        val sql = """
            SELECT count(*) FROM board_tb b
            WHERE b.board_vector <=> :vector< :threshold
        """.trimIndent()

        return jdbcTemplate.queryForObject(sql, mapOf("vector" to vector, "threshold" to threshold), Long::class.java)?:0L
    }
}