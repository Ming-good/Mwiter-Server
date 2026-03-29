package org.ming.mwiter.batch.repository.dto

data class KeywordDto(
    val tag:String,
    val keyword: List<String> = emptyList()
)