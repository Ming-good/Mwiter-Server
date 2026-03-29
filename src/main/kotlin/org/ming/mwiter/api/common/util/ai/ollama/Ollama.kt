package org.ming.mwiter.api.common.util.ai.ollama

import kotlinx.coroutines.reactor.awaitSingle
import org.ming.mwiter.api.common.util.ai.AiApi
import org.ming.mwiter.api.common.util.ai.ProptCont
import org.springframework.web.reactive.function.client.WebClient

class Ollama: AiApi<String> {
    private val client = WebClient.builder().baseUrl("http://localhost:11434").build()

    override suspend fun generate(content: String, proptCont: ProptCont): String {
        val generate = proptCont.generate(content)

        val requestBody = mapOf(
            "model" to generate.model,
            "prompt" to generate.prompt,
            "stream" to false
        )

        return client.post()
            .uri("/api/generate")
            .bodyValue(requestBody)
            .retrieve()
            .bodyToMono(Map::class.java)
            .map { it["response"] as String }
            .awaitSingle()
    }
}