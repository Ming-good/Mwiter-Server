package org.ming.mwiter.api.common.aop

import org.aspectj.lang.ProceedingJoinPoint
import org.aspectj.lang.annotation.Around
import org.aspectj.lang.annotation.Aspect
import org.ming.mwiter.api.common.util.log
import org.springframework.stereotype.Component

@Aspect
@Component
class LoggingAspect {
    private val log = log()
    @Around("execution(* org.ming.mwiter.api.controller..*.*(..))")
    fun logBusiness(joinPoint: ProceedingJoinPoint): Any? {
        val start = System.currentTimeMillis()
        val controller = joinPoint.signature.declaringType.simpleName
        val method = joinPoint.signature.name

        log.info("▶ [$controller].$method REQUEST: ${joinPoint.args.joinToString()}")

        val result = joinPoint.proceed()

        log.info("◀ [$controller].$method RESPONSE (${System.currentTimeMillis() - start}ms):")

        return result
    }

}