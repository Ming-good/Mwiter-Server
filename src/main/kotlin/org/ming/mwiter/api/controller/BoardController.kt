package org.ming.mwiter.api.controller

import org.ming.mwiter.api.common.dto.CommonResDto
import org.ming.mwiter.api.common.enum.ResultCode
import org.ming.mwiter.domain.board.dto.BaordReq
import org.ming.mwiter.domain.board.dto.BoardRes
import org.ming.mwiter.domain.board.service.BoardService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

@RestController
class BoardController(
    private val boardService: BoardService
) {
    @GetMapping("/api/v1/board/list")
    fun boardList(): ResponseEntity<CommonResDto<List<BoardRes.MainViewNews>>> {
        return ResponseEntity.ok(CommonResDto.of(ResultCode.SUCCESS, boardService.selectBoardList()))
    }


    @GetMapping("/api/v1/board/search")
    fun searchBoardList(boardSearch: BaordReq.SearchBoard): ResponseEntity<CommonResDto<List<BoardRes.MainViewNews>>> {
        return ResponseEntity.ok(CommonResDto.of(ResultCode.SUCCESS, boardService.selectSearchBoardList(boardSearch)))
    }
}