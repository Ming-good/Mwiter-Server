package org.ming.mwiter.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.web.reactive.function.client.WebClient

@Configuration
class HttpConfig {
    @Bean
    fun webClient(builder: WebClient.Builder): WebClient {
        return builder.build()
    }
}