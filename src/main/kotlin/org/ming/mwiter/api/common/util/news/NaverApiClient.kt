package org.ming.mwiter.api.common.util.news

import org.ming.mwiter.batch.naver.dto.NaverNewsItem
import org.ming.mwiter.batch.naver.dto.NaverNewsRes
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.bodyToMono
import reactor.core.publisher.Mono

@Component
class NaverApiClient(
    private val webClientBuilder: WebClient.Builder,
    @Value("\${naver.id}") private val clientId: String,
    @Value("\${naver.secret}") private val clientSecret: String
) {
    private val webClient = webClientBuilder.baseUrl("https://openapi.naver.com").build()
    fun getNaverNewsList(query:String, display:Int): Mono<List<NaverNewsItem>> {
        return webClient.get()
            .uri { uriBuilder ->
                uriBuilder
                    .path("/v1/search/news.json")
                    .queryParam("query", query)
                    .queryParam("display", display)
                    .queryParam("sort", "sim")
                    .build()
            }
            .header("X-Naver-Client-Id", clientId)
            .header("X-Naver-Client-Secret", clientSecret)
            .retrieve()
            .bodyToMono<NaverNewsRes>()
            .map { it.items ?: emptyList() }
            .onErrorReturn(emptyList())
    }
}