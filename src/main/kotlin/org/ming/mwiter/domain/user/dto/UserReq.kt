package org.ming.mwiter.domain.user.dto

class UserReq {
    data class CreateUserTags(
        val tagNoList:List<Long>,
        val userNo:Long
    )
}