package com.example.voiceassistant.network.model

import com.google.gson.annotations.SerializedName

data class ChatResponse(
    val id: String,
    val type: String,
    val role: String,
    val content: List<ContentBlock>,
    val model: String,
    @SerializedName("stop_reason") val stopReason: String?,
    val usage: Usage
) {
    data class ContentBlock(
        val type: String,
        val text: String
    )

    data class Usage(
        @SerializedName("input_tokens") val inputTokens: Int,
        @SerializedName("output_tokens") val outputTokens: Int
    )

    fun extractText(): String =
        content.filter { it.type == "text" }.joinToString("") { it.text }
}
