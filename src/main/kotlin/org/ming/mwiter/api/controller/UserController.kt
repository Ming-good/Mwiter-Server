package org.ming.mwiter.api.controller

import org.ming.mwiter.api.common.dto.CommonResDto
import org.ming.mwiter.api.common.enum.ResultCode
import org.ming.mwiter.api.common.util.log
import org.ming.mwiter.domain.user.dto.UserReq
import org.ming.mwiter.domain.user.service.UserService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Controller
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping

@Controller
@RequestMapping("/api/v1/user")
class UserController(
    private val userService: UserService
) {
    private val log = log()

    @PostMapping("tags")
    fun saveUserTags(@RequestBody createUserTags: UserReq.CreateUserTags):ResponseEntity<CommonResDto<String>>  {

        userService.createUserTag(createUserTags)
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(CommonResDto.of(ResultCode.SUCCESS, null))
    }

    @PostMapping("login/google")
    fun authGoogleUser() {

    }
}