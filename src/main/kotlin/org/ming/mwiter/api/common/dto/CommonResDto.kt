package org.ming.mwiter.api.common.dto

import org.ming.mwiter.api.common.enum.ResultCode

data class CommonResDto<T>(
    val status: String,
    val msg: String?,
    val data: T? = null,
    val errorCode: String? = null
) {
    companion object {
        fun <T> of(result: ResultCode, data:T?=null): CommonResDto<T> {
            return CommonResDto(
                status = result.status,
                msg = result.msg,
                data = data
            )
        }
    }
}
