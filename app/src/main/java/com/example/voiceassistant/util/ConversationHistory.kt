package com.example.voiceassistant.util

import com.example.voiceassistant.network.model.ChatRequest

class ConversationHistory(private val maxTurns: Int = 10) {

    private val messages = mutableListOf<ChatRequest.Message>()

    fun addUserMessage(text: String) {
        messages.add(ChatRequest.Message(role = "user", content = text))
        trim()
    }

    fun addAssistantMessage(text: String) {
        messages.add(ChatRequest.Message(role = "assistant", content = text))
        trim()
    }

    fun getMessages(): List<ChatRequest.Message> = messages.toList()

    fun clear() = messages.clear()

    private fun trim() {
        while (messages.size > maxTurns * 2) {
            messages.removeAt(0)
        }
    }
}
