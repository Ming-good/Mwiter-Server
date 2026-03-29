package org.ming.mwiter.batch.repository.entity

import com.pgvector.PGvector

class KeywordEntity(
    var keyNo:Long?=null,
    val tagNo: Long?=null,
    val keyword:String?=null,
    var keywordVector: PGvector?=null,
    val regDt:String?=null,
    val updDt:String?=null
)
