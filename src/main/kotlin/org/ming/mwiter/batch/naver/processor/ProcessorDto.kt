package org.ming.mwiter.batch.naver.processor

import org.ming.mwiter.domain.board.entity.BoardEntity
import org.ming.mwiter.domain.tag.entity.KeywordEntity

data class ProcessorDto(
    val keywords: KeywordEntity,
    val boardList: List<BoardEntity>
)
