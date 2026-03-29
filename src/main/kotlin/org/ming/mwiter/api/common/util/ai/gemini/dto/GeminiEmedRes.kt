package org.ming.mwiter.api.common.util.ai.gemini.dto

data class GeminiEmbeddingResponse(
    val embedding: GeminiVector
)

data class GeminiVector(val values: FloatArray)