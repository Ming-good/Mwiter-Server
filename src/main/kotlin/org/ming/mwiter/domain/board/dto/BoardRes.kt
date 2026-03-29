package org.ming.mwiter.domain.board.dto

class BoardRes{
    data class MainViewNews(
        val title: String,
        val description: String,
        val originallink: String,
        val thumbnaillink: String?=null,
        val publishDt: String,
        val hashTags: List<String>
    )
}
