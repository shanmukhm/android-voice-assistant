package com.example.voiceassistant.network.model

import com.google.gson.annotations.SerializedName

data class ChatRequest(
    val model: String = "claude-sonnet-4-6",
    @SerializedName("max_tokens") val maxTokens: Int = 1024,
    val system: String = "You are a concise voice assistant. " +
        "Respond in natural spoken English. " +
        "Keep answers to 2 to 4 sentences maximum. " +
        "Never use markdown, bullet points, numbers, or any special formatting.",
    val messages: List<Message>
) {
    data class Message(
        val role: String,
        val content: String
    )
}
