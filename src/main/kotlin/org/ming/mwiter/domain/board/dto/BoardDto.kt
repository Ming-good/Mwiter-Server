package org.ming.mwiter.domain.board.dto

interface BoardDto{
    val boardNo:Long
    val title: String
    val description: String
    val originallink: String
    val thumbnaillink: String
    val regDt: String
    val hashTags: String
}
