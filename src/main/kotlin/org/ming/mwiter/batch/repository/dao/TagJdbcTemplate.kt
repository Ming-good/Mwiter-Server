package org.ming.mwiter.batch.repository.dao

import org.ming.mwiter.api.common.util.log
import org.ming.mwiter.batch.repository.dto.TagDto
import org.springframework.jdbc.core.DataClassRowMapper
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Repository

@Repository
class TagJdbcTemplate(
    private val jdbcTemplate: JdbcTemplate
) {
    private val log = log()
    fun selectTagList():List<TagDto>? {
        try {
            val sql:String = "SELECT tag_no,tag_nm FROM tag_tb".trim()
            return jdbcTemplate.query(sql, DataClassRowMapper(TagDto::class.java))
        } catch (e: Exception) {
            log.error("[ERROR] ${e.message}", e)
        }
        return null
    }

}