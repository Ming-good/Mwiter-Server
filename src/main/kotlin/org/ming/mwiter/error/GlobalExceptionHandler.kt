package org.ming.mwiter.error

import org.ming.mwiter.api.common.util.log
import org.springframework.context.MessageSource
import org.springframework.context.i18n.LocaleContextHolder
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class GlobalExceptionHandler(
    private val messageSource: MessageSource
) {
    val log = log()
    @ExceptionHandler(Exception::class)
    fun commonException(ex: Exception): ResponseEntity<ErrorDto> {
        val errCd = "TAG.001"
        val message = messageSource.getMessage(errCd,null, LocaleContextHolder.getLocale())
        log.error("[ERROR] ${message} : ${ex.message}")
        return ResponseEntity
            .status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(
                ErrorDto(errCd, message)
            )
    }
}