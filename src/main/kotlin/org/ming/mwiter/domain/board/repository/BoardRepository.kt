package org.ming.mwiter.domain.board.repository

import io.lettuce.core.dynamic.annotation.Param
import org.ming.mwiter.domain.board.dto.BoardDto
import org.ming.mwiter.domain.board.entity.BoardEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query

interface BoardRepository: JpaRepository<BoardEntity, Long> {

    @Query(value = """
        SELECT count(*) FROM board_tb b
        WHERE b.board_vector <=> cast(:vector as vector) < :threshold
    """, nativeQuery = true)
    fun countSimilar(
        @Param("vector") vector: String,
        @Param("threshold") threshold: Double = 0.1
    ): Long

    @Query("""
        SELECT 
            title,
            description,
            originallink,
            thumbnaillink,
            hash_tags AS hashTags,
            reg_dt as publishDt
        FROM board_tb 
        WHERE board_vector <=> cast(:vector as vector) < :threshold
        ORDER BY board_vector <=> cast(:vector as vector) ASC
        LIMIT 50
    """, nativeQuery = true)
    fun findUserContents(
        @Param("vector") vector: String,
        @Param("threshold") threshold: Double = 0.3
    ) : List<BoardDto>

    @Query("""
        SELECT 
            board_no,
            row_number() OVER () as ranking
        FROM board_tb 
        WHERE board_vector <=> cast(:vector as vector) < :threshold
        ORDER BY board_vector <=> cast(:vector as vector) ASC
        LIMIT 300
    """, nativeQuery = true)
    fun findBoardIdListByBoardVector(
        @Param("vector") vector: String,
        @Param("threshold") threshold: Double = 0.3
    ) : List<String>
}