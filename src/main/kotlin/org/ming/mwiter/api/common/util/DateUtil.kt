package org.ming.mwiter.api.common.util

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter

object DateUtil {
    private val log = log()

    fun toMilli(pubDate: String?, formatter: DateTimeFormatter): Long {
        if (pubDate.isNullOrBlank()) return 0L

        return try {
            val dateTime = OffsetDateTime.parse(pubDate, formatter)
            dateTime.toInstant().toEpochMilli()
        } catch (e: Exception) {
            log.error("날짜 파싱 실패: $pubDate | 에러: ${e.message}")
            0L
        }
    }

    fun toYmdHms(pubDate: String?, formatter: DateTimeFormatter): String {
        if (pubDate.isNullOrBlank()) return ""

        return try {
            val dateTime = OffsetDateTime.parse(pubDate, formatter)
            dateTime.format(DateTimeFormatter.ofPattern("yyyyMMddHH24mmss"))
        } catch (e: Exception) {
            log.error("날짜 파싱 실패: $pubDate | 에러: ${e.message}")
            ""
        }
    }

    fun today():String = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"))
    fun todayDtTm():String = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHH24mmss"))
}