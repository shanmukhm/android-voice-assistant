package com.example.voiceassistant.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.voiceassistant.network.AnthropicClient
import com.example.voiceassistant.repository.AssistantRepository
import com.example.voiceassistant.ui.MainViewModel
import com.example.voiceassistant.util.ConversationHistory

object AppModule {

    fun provideViewModelFactory(): ViewModelProvider.Factory =
        object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val repo = AssistantRepository(AnthropicClient.service, ConversationHistory())
                return MainViewModel(repo) as T
            }
        }
}
