package com.example.voiceassistant.repository

import com.example.voiceassistant.network.AnthropicApiService
import com.example.voiceassistant.network.model.ChatRequest
import com.example.voiceassistant.util.ConversationHistory
import kotlinx.coroutines.CancellationException

class AssistantRepository(
    private val api: AnthropicApiService,
    private val history: ConversationHistory
) {

    suspend fun sendMessage(userText: String): Result<String> {
        history.addUserMessage(userText)
        return try {
            val response = api.sendMessage(ChatRequest(messages = history.getMessages()))
            val reply = response.extractText()
            history.addAssistantMessage(reply)
            Result.success(reply)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            history.clear()
            Result.failure(e)
        }
    }

    fun clearHistory() = history.clear()
}
