package org.ming.mwiter.batch.naver.dto

import org.ming.mwiter.api.common.util.DateUtil
import java.time.format.DateTimeFormatter

data class NaverNewsItem(
    val title:String,
    val originallink:String,
    val link:String,
    val description: String,
    val pubDate:String
) {
    val pubTimeStamp: String = DateUtil.toYmdHms(pubDate, DateTimeFormatter.RFC_1123_DATE_TIME)
}


