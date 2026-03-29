package org.ming.mwiter.batch.repository.entity

import com.pgvector.PGvector
import org.jsoup.Jsoup

class BoardEntity(
    title: String,
    description: String,
    val originallink: String,
    val thumbnaillink: String? = null,
    var boardVector: PGvector? = null,
    var hashTagVector: PGvector? = null,
    val hashTags:String?=null,
    val regDt:String?=null,
    val updDt:String?=null,
    val tagNo: Long?=null
) {
    val boardNo: Long? = null

    var title: String = cleanText(title)
        set(value) {
            field = cleanText(value)
        }
    var description: String = cleanText(description)
        set(value) {
            field = cleanText(value)
        }

    private fun cleanText(text: String): String = Jsoup.parse(text).text()
}
