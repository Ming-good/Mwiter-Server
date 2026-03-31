package org.ming.mwiter.domain.tag.repository

import io.lettuce.core.dynamic.annotation.Param
import org.ming.mwiter.api.common.util.today
import org.ming.mwiter.domain.tag.dto.HashTagDto
import org.ming.mwiter.domain.tag.entity.KeywordEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query

interface KeywordRepository: JpaRepository<KeywordEntity, Long> {
    @Query(
        """
          SELECT COUNT(*) FROM keyword_tb k WHERE k.keyword_vector <=> cast(:vector as vector) < :threshold
        """, nativeQuery = true
    )
    fun countSimilar(
        @Param("vector") vector: String,
        @Param("threshold") threshold: Double = 0.1
    ): Long

    @Query(
        """
        WITH top3_key_centroid AS (
            select k.keyword, k.keyword_vector
            from keyword_tb k
            where (k.keyword_vector <=> cast(:vector as vector)) < :threshold
            order by (k.keyword_vector <=> cast(:vector as vector)) asc
            limit 3
        )
        select 
            String_AGG('#' || keyword, ', ' ) as hashTag, 
            avg(keyword_vector)::text as avgTop3KeywordVector
        from top3_key_centroid
    """, nativeQuery = true
    )
    fun findByKeywordVector(
        @Param("vector") vector: String,
        @Param("threshold") threshold: Double = 0.35
    ): HashTagDto


    @Query(
        """
        select avg(keyword_vector)::text 
        from keyword_tb
        where tag_no in :tagNoList
        and reg_dt >= :regDt||'00000000'
    """, nativeQuery = true
    )
    fun findByDailyKeyword(
        @Param("tagNoList") tagNoList: List<Long>,
        @Param("regDt") regDt: String = "${today() minus 3}"
    ): String


    @Query(value = """
    SELECT avg(keyword_vector)::text  
    FROM keyword_tb 
    WHERE keyword LIKE ANY (CAST(:keywords AS text[]))
    """, nativeQuery = true)
    fun findBySearchKeywordsVector(@Param("keywords") keywords: Array<String>): String

}