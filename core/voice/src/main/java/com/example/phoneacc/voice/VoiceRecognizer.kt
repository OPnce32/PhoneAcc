package com.example.phoneacc.voice

interface VoiceRecognizer {
    fun start(
        onPartial: (String) -> Unit,
        onFinal: (String) -> Unit,
        onError: (Throwable) -> Unit
    )

    fun stop()
}
