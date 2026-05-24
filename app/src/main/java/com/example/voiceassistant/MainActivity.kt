package com.example.voiceassistant

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.example.voiceassistant.audio.SpeechRecognizerManager
import com.example.voiceassistant.audio.TextToSpeechManager
import com.example.voiceassistant.databinding.ActivityMainBinding
import com.example.voiceassistant.di.AppModule
import com.example.voiceassistant.ui.MainViewModel
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var sttManager: SpeechRecognizerManager
    private lateinit var ttsManager: TextToSpeechManager

    private val viewModel: MainViewModel by viewModels { AppModule.provideViewModelFactory() }

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) sttManager.startListening()
        else binding.statusText.text = getString(R.string.permission_required)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ttsManager = TextToSpeechManager(
            context = this,
            onSpeakingFinished = { viewModel.onSpeakingFinished() },
            onInitError = { binding.statusText.text = getString(R.string.tts_error) }
        )
        ttsManager.initialize()

        sttManager = SpeechRecognizerManager(
            context = this,
            onResult = { text -> viewModel.onSpeechResult(text) },
            onError = { code -> viewModel.onSttError(code) },
            onListeningStarted = { viewModel.onListeningStarted() },
            onListeningEnded = { viewModel.onListeningEnded() }
        )

        binding.micButton.setOnClickListener {
            when (viewModel.uiState.value) {
                is MainViewModel.UiState.Idle,
                is MainViewModel.UiState.Error -> requestMicAndListen()
                is MainViewModel.UiState.Listening -> sttManager.stopListening()
                else -> Unit
            }
        }

        observeViewModel()
    }

    override fun onStart() {
        super.onStart()
        sttManager.initialize()
    }

    override fun onStop() {
        sttManager.destroy()
        super.onStop()
    }

    override fun onDestroy() {
        ttsManager.shutdown()
        super.onDestroy()
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.uiState.collect { state -> updateUi(state) }
        }
        lifecycleScope.launch {
            viewModel.ttsEvent.collect { reply -> ttsManager.speak(reply) }
        }
    }

    private fun updateUi(state: MainViewModel.UiState) {
        binding.micButton.isEnabled = state is MainViewModel.UiState.Idle ||
                state is MainViewModel.UiState.Listening ||
                state is MainViewModel.UiState.Error

        binding.statusText.text = when (state) {
            is MainViewModel.UiState.Idle -> getString(R.string.status_idle)
            is MainViewModel.UiState.Listening -> getString(R.string.status_listening)
            is MainViewModel.UiState.Processing -> getString(R.string.status_processing)
            is MainViewModel.UiState.Speaking -> getString(R.string.status_speaking)
            is MainViewModel.UiState.Error -> state.message
        }
    }

    private fun requestMicAndListen() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
            == PackageManager.PERMISSION_GRANTED
        ) {
            sttManager.startListening()
        } else {
            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }
}
