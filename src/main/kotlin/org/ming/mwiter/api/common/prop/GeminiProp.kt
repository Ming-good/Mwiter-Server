package org.ming.mwiter.api.common.prop

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "google.gemini")
data class GeminiProp(
    val key:String
)