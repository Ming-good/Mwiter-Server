package org.ming.mwiter.api.common.util.ai.gemini

import io.netty.channel.ChannelOption
import io.netty.handler.timeout.ReadTimeoutHandler
import io.netty.handler.timeout.WriteTimeoutHandler
import kotlinx.coroutines.reactor.awaitSingleOrNull
import org.ming.mwiter.api.common.prop.GeminiProp
import org.ming.mwiter.api.common.util.ai.AiApi
import org.ming.mwiter.api.common.util.ai.ProptCont
import org.ming.mwiter.api.common.util.ai.gemini.dto.GeminiRes
import org.ming.mwiter.api.common.util.log
import org.springframework.http.client.reactive.ReactorClientHttpConnector
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.client.WebClient
import reactor.core.publisher.Mono
import reactor.netty.http.client.HttpClient
import java.time.Duration
import java.util.concurrent.TimeUnit

@Component
class GeminidApi(
    val geminiProp: GeminiProp
): AiApi<String>{
    private val log = log()
    private val httpClient = HttpClient.create()
        .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, 3000)
        .responseTimeout(Duration.ofSeconds(60))
        .doOnConnected { conn ->
            conn.addHandlerLast(ReadTimeoutHandler(60, TimeUnit.SECONDS))
            conn.addHandlerLast(WriteTimeoutHandler(60, TimeUnit.SECONDS))
        }
    private val client = WebClient.builder()
        .baseUrl("https://generativelanguage.googleapis.com")
        .clientConnector(ReactorClientHttpConnector(httpClient))
        .build()

    override suspend fun generate(content: String, proptCont:ProptCont): String {
        val generate = proptCont.generate(content)
        val model = generate.model
        val prompt = generate.prompt

        log.info("API 키 : ${geminiProp.key}")

        val requestBody = mapOf(
            "contents" to listOf(
                mapOf(
                    "parts" to listOf(
                        mapOf("text" to prompt)
                    )
                )
            ),
            "tools" to listOf(
                mapOf("google_search" to emptyMap<String, Any>())
            )
        )

        return try {
            log.info("request: ${requestBody.toString()}")
            val res = client.post()
                .uri {
                    it.path("/v1beta/models/$model:generateContent")
                        .queryParam("key", geminiProp.key)
                        .build()
                }
                .bodyValue(requestBody)
                .retrieve()
                .onStatus({ it.isError }) { response ->
                    response.bodyToMono(String::class.java).flatMap { errorBody ->
                        log.error("Gemini API 호출 에러 상세: $errorBody")
                        Mono.error(RuntimeException("Gemini API Error: $errorBody"))
                    }
                }
                .bodyToMono(GeminiRes::class.java)
                .awaitSingleOrNull()
            log.info("res: ${res}")

            res?.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: throw RuntimeException("키워드 생성 실패")
        } catch (e: Exception) {
            log.error("키워드 생성 프로세스 중 오류 발생: ${e.message}", e)
            throw RuntimeException("키워드 생성 프로세스 중 오류 발생: ${e.message}", e)
        }
    }
}