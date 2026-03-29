package org.ming.mwiter.domain.tag.service

import org.ming.mwiter.domain.tag.repository.KeywordRepository
import org.springframework.stereotype.Service

@Service
class KeywordService(
    private val keywordRepository: KeywordRepository
) {
    fun selectDailyKeywordVector(tagNoList:List<Long>):String = keywordRepository.findByDailyKeyword(tagNoList)

    fun selectSearchKeywords(keywordList:Array<String>):String = keywordRepository.findBySearchKeywordsVector(keywordList)
}