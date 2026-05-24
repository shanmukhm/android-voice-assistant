package com.example.voiceassistant.ui

import android.speech.SpeechRecognizer
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.voiceassistant.repository.AssistantRepository
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainViewModel(private val repository: AssistantRepository) : ViewModel() {

    sealed class UiState {
        object Idle : UiState()
        object Listening : UiState()
        object Processing : UiState()
        object Speaking : UiState()
        data class Error(val message: String) : UiState()
    }

    private val _uiState = MutableStateFlow<UiState>(UiState.Idle)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    // One-shot TTS event: emits the text to speak, collected once by MainActivity
    private val _ttsEvent = MutableSharedFlow<String>(
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val ttsEvent: SharedFlow<String> = _ttsEvent.asSharedFlow()

    fun onListeningStarted() {
        _uiState.value = UiState.Listening
    }

    fun onListeningEnded() {
        // Only transition if still listening — onResults arrives after this
        if (_uiState.value is UiState.Listening) {
            _uiState.value = UiState.Processing
        }
    }

    fun onSpeechResult(text: String) {
        _uiState.value = UiState.Processing
        viewModelScope.launch {
            repository.sendMessage(text)
                .onSuccess { reply ->
                    _uiState.value = UiState.Speaking
                    _ttsEvent.tryEmit(reply)
                }
                .onFailure {
                    _uiState.value = UiState.Speaking
                    _ttsEvent.tryEmit("I'm having trouble right now, please try again.")
                }
        }
    }

    fun onSpeakingFinished() {
        _uiState.value = UiState.Idle
    }

    fun onSttError(errorCode: Int) {
        val message = when (errorCode) {
            SpeechRecognizer.ERROR_NETWORK,
            SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Network error. Please check your connection."
            SpeechRecognizer.ERROR_NO_MATCH -> "Could not understand. Please try again."
            SpeechRecognizer.ERROR_AUDIO -> "Audio recording error."
            SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No speech detected. Tap to try again."
            SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Speech recognizer is busy."
            else -> "Speech recognition error."
        }
        _uiState.value = UiState.Error(message)
    }

    fun clearHistory() = repository.clearHistory()
}
