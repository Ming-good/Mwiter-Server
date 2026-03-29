package org.ming.mwiter.api.common.util.ai.gemini.dto

data class GeminiRes(
    val candidates: List<Candidate>
) {
    data class Candidate(val content: Content)
    data class Content(val parts: List<Part>)
    data class Part(val text: String)
}
