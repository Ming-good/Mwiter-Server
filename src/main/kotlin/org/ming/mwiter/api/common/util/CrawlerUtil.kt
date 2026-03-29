package org.ming.mwiter.api.common.util

import org.jsoup.Jsoup

object CrawlerUtil {
    fun getThumbnailUrl(newsUrl: String, timeout: Int = 3000): String? {
        return try {
            val document = Jsoup.connect(newsUrl)
                .userAgent("Mozilla/5.0")
                .timeout(timeout)
                .get()

            document.select("meta[property=og:image]").attr("content")
                .takeIf { it.isNotBlank() }
        } catch (e: Exception) {
            null
        }
    }
}