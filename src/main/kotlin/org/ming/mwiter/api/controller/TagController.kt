package org.ming.mwiter.api.controller

import org.ming.mwiter.api.common.dto.CommonResDto
import org.ming.mwiter.api.common.enum.ResultCode
import org.ming.mwiter.api.common.util.log
import org.ming.mwiter.batch.repository.dao.TagJdbcTemplate
import org.ming.mwiter.domain.tag.service.TagService
import org.ming.mwiter.schedul.NaverNewsBatchScheduler
import org.ming.test.jpa.JpaTemplate
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController


@RestController
@RequestMapping("/api/v1/tag")
class TagController(
    val tagService: TagService,
    val naverNewsBatchScheduler: NaverNewsBatchScheduler,
    val tagTemplate: TagJdbcTemplate
) {
    val log = log()

    @GetMapping("/cate/list")
    fun tagList(): ResponseEntity<CommonResDto<List<Pair<String, Long?>>>?> {
        val map = tagService.selectTagList().map { it.tagNm to it.tagNo }
        return ResponseEntity.ok(CommonResDto.of(result = ResultCode.SUCCESS, data = map))
    }

    @PostMapping("/cate/init")
    suspend fun initTagList(): ResponseEntity<CommonResDto<String>> {
        tagTemplate.selectTagList()?.forEach { log.info(it.tagNm) }
//        tagService.saveInitTagList()
        return ResponseEntity.ok(CommonResDto.of(result = ResultCode.SUCCESS, data = ""))
    }

    @PostMapping("/test2")
    suspend fun test2(): ResponseEntity<CommonResDto<String>> {
        naverNewsBatchScheduler.launchJob("test")
        return ResponseEntity.ok(CommonResDto.of(result = ResultCode.SUCCESS, data = ""))
    }
}
