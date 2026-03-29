package org.ming.mwiter.api.common.util.ai

interface AiApi<T> {
    suspend fun generate(content: String, proptCont: ProptCont): T
}