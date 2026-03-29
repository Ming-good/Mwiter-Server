package org.ming.mwiter.domain.board.service

import org.ming.mwiter.api.common.util.KomoranUtil
import org.ming.mwiter.api.common.util.log
import org.ming.mwiter.domain.board.dto.BaordReq
import org.ming.mwiter.domain.board.dto.BoardRes
import org.ming.mwiter.domain.board.repository.BoardRepository
import org.ming.mwiter.domain.tag.service.KeywordService
import org.ming.mwiter.domain.user.service.UserService
import org.springframework.data.redis.core.StringRedisTemplate
import org.springframework.stereotype.Service

@Service
class BoardService(
    private val boardRepository: BoardRepository,
    private val userService: UserService,
    private val keywordService: KeywordService,
    private val redisTemplate: StringRedisTemplate
) {
    private val log = log()

    fun selectBoardList():List<BoardRes.MainViewNews> {
        val size = redisTemplate.opsForList().size("user:contents:2")
            .takeIf { it == null && it == 0L }
            .let {

            }

//        if (size > 0) {
//
//        }

        val userEntity = userService.selectUserInfo(2)
        return boardRepository.findUserContents(userEntity?.preferenceVector.toString())
            .map {content ->
            BoardRes.MainViewNews(
                title = content.title,
                description = content.description,
                originallink = content.originallink,
                thumbnaillink = content.thumbnaillink,
                publishDt = content.publishDt,
                hashTags = content.hashTags.split(",")
                    .map { it.trim() }
                    .filter { it.isNotBlank() }
            )
        }
    }

    fun selectSearchBoardList(boardSearch: BaordReq.SearchBoard):List<BoardRes.MainViewNews> {
        val keywords = KomoranUtil.extractKeywords(boardSearch.keyword)
            .map {"%${it}%"}

        val searchKeywords = keywordService.selectSearchKeywords(keywords.toTypedArray())

        return boardRepository.findUserContents(searchKeywords)
            .map { content ->
                BoardRes.MainViewNews(
                    title = content.title,
                    description = content.description,
                    originallink = content.originallink,
                    thumbnaillink = content.thumbnaillink,
                    publishDt = content.publishDt,
                    hashTags = content.hashTags.split(",")
                        .map { it.trim() }
                        .filter { it.isNotBlank() }
                )
            }
            .takeIf { it.isNullOrEmpty() }
            ?:emptyList()
    }
}