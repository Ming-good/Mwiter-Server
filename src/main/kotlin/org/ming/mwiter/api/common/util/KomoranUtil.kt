package org.ming.mwiter.api.common.util

import kr.co.shineware.nlp.komoran.constant.DEFAULT_MODEL
import kr.co.shineware.nlp.komoran.core.Komoran

object KomoranUtil {
    private val komoran = Komoran(DEFAULT_MODEL.FULL)

    fun extractKeywords(text: String): List<String> {
        return try {
            komoran.analyze(text).nouns.distinct()
        } catch (e: Exception) {
            emptyList()
        }
    }
}