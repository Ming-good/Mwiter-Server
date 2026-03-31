package org.ming.mwiter.domain.board.dto

class BoardRes{
    data class MainViewNews(
        val title: String,
        val description: String,
        val originallink: String,
        val thumbnaillink: String?=null,
        val publishDt: String,
        val hashTags: List<String>
    ) {
        companion object {
            fun from(dto: BoardDto): MainViewNews =
                MainViewNews(
                    title = dto.title,
                    description = dto.description,
                    originallink = dto.originallink,
                    thumbnaillink = dto.thumbnaillink,
                    publishDt = dto.regDt,
                    hashTags = dto.hashTags.split(",")
                        .map { it.trim() }
                        .filter { it.isNotBlank() }
                )
        }
    }
}
