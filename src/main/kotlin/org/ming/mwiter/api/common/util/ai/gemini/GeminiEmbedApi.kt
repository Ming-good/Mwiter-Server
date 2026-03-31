package org.ming.mwiter.api.common.util.ai.gemini

import kotlinx.coroutines.reactor.awaitSingleOrNull
import org.ming.mwiter.api.common.prop.GeminiProp
import org.ming.mwiter.api.common.util.ai.AiApi
import org.ming.mwiter.api.common.util.ai.ProptCont
import org.ming.mwiter.api.common.util.ai.gemini.dto.GeminiEmbeddingResponse
import org.ming.mwiter.api.common.util.log
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.WebClientResponseException
import reactor.core.publisher.Mono
import reactor.util.retry.Retry
import java.time.Duration

@Component
class GeminiEmbedApi(
    val geminiProp: GeminiProp
): AiApi<FloatArray>{
    private val log = log()
    private val client = WebClient.builder().baseUrl("https://generativelanguage.googleapis.com").build()
    override suspend fun generate(content: String, proptCont:ProptCont): FloatArray {
        val generate = proptCont.generate(content)
        val model = generate.model
        val prompt = generate.prompt

        val requestBody = mapOf(
            "content" to mapOf(
                "parts" to listOf(
                    mapOf("text" to prompt)
                )
            ),
            "output_dimensionality" to "768"
        )

        try {
            val res = client.post()
                .uri {
                    it.path("/v1beta/models/$model")
                        .queryParam("key", geminiProp.key)
                        .build()
                }
                .bodyValue(requestBody)
                .retrieve()
                .onStatus({it.is5xxServerError}) {res ->
                    log.error("[ERROR][GeminiEmbedApi] 임베딩 생성 프로세스 중 오류 발생 ${res.statusCode()}")
                    Mono.error(RuntimeException("임베딩 생성 프로세스 중 오류 발생: ${res.statusCode()}"))
                }
                .bodyToMono(GeminiEmbeddingResponse::class.java)
                .retryWhen(
                    Retry.backoff(2, Duration.ofSeconds(2))
                        .filter { it is WebClientResponseException.ServiceUnavailable || it.message?.contains("503") == true}
                        .doBeforeRetry { log.info("Gemini 임베딩 503 감지, 재시도") }
                )
                .awaitSingleOrNull()

            return res?.embedding?.values ?: throw RuntimeException("임베딩 생성 실패")
        } catch (e: Exception) {
            log.error("[ERROR][GeminiEmbedApi] 임베딩 생성 프로세스 중 오류 발생 ${e.message}")
            throw RuntimeException("임베딩 생성 프로세스 중 오류 발생: ${e.message}", e)
        }
    }
}