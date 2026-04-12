package org.ming.mwiter.domain.board.service

import org.ming.mwiter.api.common.util.KomoranUtil
import org.ming.mwiter.api.common.util.executeTransaction
import org.ming.mwiter.api.common.util.log
import org.ming.mwiter.domain.board.dto.BaordReq
import org.ming.mwiter.domain.board.dto.BoardRes
import org.ming.mwiter.domain.board.repository.BoardRepository
import org.ming.mwiter.domain.tag.service.KeywordService
import org.ming.mwiter.domain.user.service.UserService
import org.springframework.data.redis.core.StringRedisTemplate
import org.springframework.stereotype.Service
import java.util.concurrent.TimeUnit

@Service
class BoardService(
    private val boardRepository: BoardRepository,
    private val userService: UserService,
    private val keywordService: KeywordService,
    private val redisTemplate: StringRedisTemplate
) {
    private val log = log()

    fun selectBoardList():List<BoardRes.MainViewNews> {
        val size = redisTemplate.opsForList().size("user:contents:2")?: 0L

        if (size > 0L) {
            val range = redisTemplate.opsForList().range("user:contents:2", 0, size - 1)
            requireNotNull(range)
            return fetchSortedBoardList(range)
        }

        val userEntity = userService.selectUserInfoByUserNo(2)
        val boardList = boardRepository.findUserContents(vector = userEntity?.preferenceVector.toString())

        val boardIds = boardList.map { "${it.boardNo}"}

        redisTemplate.executeTransaction<List<Any>>( { ops ->
            val boundListOps = ops.boundListOps("user:contents:2")
            boundListOps.rightPushAll(*boardIds.toTypedArray())
            boundListOps.expire(1, TimeUnit.MINUTES)
        })
        return boardList.map {BoardRes.MainViewNews.from(it)}
    }

    fun selectSearchBoardList(boardSearch: BaordReq.SearchBoard):List<BoardRes.MainViewNews> {
        val keywords = KomoranUtil.extractKeywords(boardSearch.keyword).map {"%${it}%"}
        val searchKeywords = keywordService.selectSearchKeywords(keywords.toTypedArray())

        return boardRepository.findUserContents(vector = searchKeywords)
            .map {BoardRes.MainViewNews.from(it)}
            .takeIf { it.isNotEmpty() }
            ?:emptyList()
    }

    private fun fetchSortedBoardList(cacheIds:List<String>): List<BoardRes.MainViewNews> {
        val boardIds = cacheIds.mapNotNull { it.toLongOrNull() }
        if (boardIds.isEmpty()) return emptyList()

        val boardList = boardRepository.findByBoardNoIn(boardIds)
        val boardMap = boardList.associateBy{ it.boardNo }

        return boardIds.mapNotNull {boardMap[it]}
                    .map {BoardRes.MainViewNews.from(it)}

    }
}