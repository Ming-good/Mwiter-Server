package org.ming.mwiter.domain.tag.repository

import org.ming.mwiter.domain.tag.entity.TagEntity
import org.springframework.data.jpa.repository.JpaRepository

interface TagRepository : JpaRepository<TagEntity, Long> {
    fun findByTagNm(tagNm:String): List<TagEntity>
}