package org.ming.mwiter.api.common.filter

import org.ming.mwiter.api.common.util.log
import org.springframework.stereotype.Component
import org.springframework.web.server.ServerWebExchange
import org.springframework.web.server.WebFilter
import org.springframework.web.server.WebFilterChain
import reactor.core.publisher.Mono
import java.util.UUID

@Component
class LoggingFilter : WebFilter {
    private val log = log()
    override fun filter(
        exchange: ServerWebExchange,
        chain: WebFilterChain
    ): Mono<Void?> {
        val traceId = UUID.randomUUID().toString().substring(0,8)
        exchange.response.headers.add("X-Trace-Id", traceId)
        log.info("START [${traceId}] [${exchange.request.remoteAddress}] [${exchange.request.method}] ${exchange.request.path} ")
        return chain.filter(exchange)
            .contextWrite { context -> context.put("traceId", traceId) }
    }
}