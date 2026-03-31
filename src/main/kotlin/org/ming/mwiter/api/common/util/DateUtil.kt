package org.ming.mwiter.api.common.util

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter

@JvmInline
value class DateUtil(val date: LocalDate= LocalDate.now()) {
    fun toMilli(pubDate: String?, formatter: DateTimeFormatter): Long {
        if (pubDate.isNullOrBlank()) return 0L

        return try {
            val dateTime = OffsetDateTime.parse(pubDate, formatter)
            dateTime.toInstant().toEpochMilli()
        } catch (e: Exception) {
            0L
        }
    }

    fun toYmdHms(pubDate: String?, formatter: DateTimeFormatter): String {
        if (pubDate.isNullOrBlank()) return ""

        return try {
            val dateTime = OffsetDateTime.parse(pubDate, formatter)
            dateTime.format(DateTimeFormatter.ofPattern("yyyyMMddHH24mmss"))
        } catch (e: Exception) {
            ""
        }
    }

    infix fun minus(days:Long): DateUtil = DateUtil(date.minusDays(days))
    infix fun plus(days:Long):DateUtil = DateUtil(date.plusDays(days))
    override fun toString() :String = date.format(DateTimeFormatter.ofPattern("yyyyMMdd"))
    fun todayDtTm():String = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHH24mmss"))
}

fun today() = DateUtil()