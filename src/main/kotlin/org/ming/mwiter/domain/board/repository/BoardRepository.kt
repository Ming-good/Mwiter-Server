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
        SELECT *
        FROM (
            SELECT 
                board_no AS boardNo,
                title,
                description,
                originallink,
                thumbnaillink,
                hash_tags AS hashTags,
                reg_dt AS regDt
            FROM board_tb
            WHERE board_vector <=> cast(:vector as vector) < :threshold
            ORDER BY board_vector <=> cast(:vector as vector) ASC
            LIMIT 50
        ) as b
        LEFT JOIN user_like_tb l
        ON b.board_no = l.board_no
        AND l.user_no = :userNo
        ORDER BY regDt DESC
    """, nativeQuery = true)
    fun findUserContents(
        @Param("userNo") userNo:Long = 2,
        @Param("vector") vector: String,
        @Param("threshold") threshold: Double = 0.3
    ) : List<BoardDto>

    fun findByBoardNoIn(ids:List<Long>) : List<BoardDto>
}