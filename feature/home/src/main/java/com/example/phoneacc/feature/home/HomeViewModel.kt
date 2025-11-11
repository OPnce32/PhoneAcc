package com.example.phoneacc.feature.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.phoneacc.actions.aal.AAL
import com.example.phoneacc.nlu.CommandParser
import com.example.phoneacc.service.accessibility.AALExecutorBinder
import com.example.phoneacc.voice.AndroidSpeechRecognizerProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val parser = CommandParser()
    private val recognizer = AndroidSpeechRecognizerProvider(application)

    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state.asStateFlow()

    var executorBinder: AALExecutorBinder? = null

    fun onMicClicked() {
        if (_state.value.isListening) {
            recognizer.stop()
            _state.value = _state.value.copy(isListening = false)
            return
        }
        _state.value = _state.value.copy(isListening = true, lastPartial = null, errorMessage = null)
        recognizer.start(
            onPartial = { text -> _state.value = _state.value.copy(lastPartial = text) },
            onFinal = { text -> onSpeechResult(text) },
            onError = { throwable -> _state.value = _state.value.copy(isListening = false, errorMessage = throwable.message) }
        )
    }

    private fun onSpeechResult(text: String) {
        recognizer.stop()
        val steps = parser.parse(text)
        if (steps.isEmpty()) {
            _state.value = _state.value.copy(isListening = false, errorMessage = "Команда не распознана")
        } else {
            _state.value = _state.value.copy(
                isListening = false,
                lastPartial = null,
                history = (listOf(text) + _state.value.history).take(10),
                errorMessage = null
            )
            executeSteps(steps)
        }
    }

    private fun executeSteps(steps: List<AAL>) {
        viewModelScope.launch {
            executorBinder?.execute(steps)
        }
    }

    override fun onCleared() {
        super.onCleared()
        recognizer.stop()
    }
}
