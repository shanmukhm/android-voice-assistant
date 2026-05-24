package com.example.voiceassistant.util

import com.example.voiceassistant.BuildConfig

object ApiKeyProvider {
    val anthropicApiKey: String
        get() {
            val key = BuildConfig.ANTHROPIC_API_KEY
            check(key.isNotBlank()) {
                "ANTHROPIC_API_KEY is missing. Add it to local.properties."
            }
            return key
        }
}
