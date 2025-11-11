package com.example.phoneacc.voice

import android.content.Context
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log
import java.util.Locale

class AndroidSpeechRecognizerProvider(
    private val context: Context,
    private val vadTimeoutMs: Long = 3000L
) : VoiceRecognizer {

    private var speechRecognizer: SpeechRecognizer? = null
    private var handler: Handler = Handler(Looper.getMainLooper())

    override fun start(onPartial: (String) -> Unit, onFinal: (String) -> Unit, onError: (Throwable) -> Unit) {
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            onError(IllegalStateException("Speech recognition not available"))
            return
        }
        stop()
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
            setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    scheduleVadStop()
                }

                override fun onBeginningOfSpeech() {
                    scheduleVadStop()
                }

                override fun onRmsChanged(rmsdB: Float) {
                    scheduleVadStop()
                }

                override fun onBufferReceived(buffer: ByteArray?) = Unit

                override fun onEndOfSpeech() {
                    scheduleVadStop()
                }

                override fun onError(error: Int) {
                    onError(RuntimeException("Speech error: $error"))
                }

                override fun onResults(results: Bundle?) {
                    val text = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                    if (text != null) {
                        onFinal(text)
                    }
                }

                override fun onPartialResults(partialResults: Bundle?) {
                    val text = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                    if (text != null) {
                        onPartial(text)
                    }
                    scheduleVadStop()
                }

                override fun onEvent(eventType: Int, params: Bundle?) = Unit
            })
            startListening(RecognizerIntent.getVoiceDetailsIntent(context)?.apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            } ?: IntentFactory.defaultIntent())
        }
    }

    override fun stop() {
        handler.removeCallbacksAndMessages(null)
        speechRecognizer?.let {
            it.stopListening()
            it.cancel()
            it.destroy()
        }
        speechRecognizer = null
    }

    private fun scheduleVadStop() {
        handler.removeCallbacksAndMessages(null)
        handler.postDelayed({
            Log.d(TAG, "VAD timeout reached, stopping recognizer")
            stop()
        }, vadTimeoutMs)
    }

    private object IntentFactory {
        fun defaultIntent(): android.content.Intent = android.content.Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        }
    }

    companion object {
        private const val TAG = "AndroidASR"
        // TODO: Provide Vosk fallback when bundled models become available.
    }
}
