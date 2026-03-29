package org.ming.mwiter.batch.naver.dto

data class NaverNewsRes(
    val lastBuildDate:String,
    val total:String,
    val start:String,
    val display:String,
    val items:List<NaverNewsItem> = emptyList()
)
