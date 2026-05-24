package com.example.voiceassistant.network

import com.example.voiceassistant.network.model.ChatRequest
import com.example.voiceassistant.network.model.ChatResponse
import retrofit2.http.Body
import retrofit2.http.POST

interface AnthropicApiService {
    @POST("v1/messages")
    suspend fun sendMessage(@Body request: ChatRequest): ChatResponse
}
