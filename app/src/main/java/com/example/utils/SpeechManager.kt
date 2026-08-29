package com.example.utils

import android.content.Context
import android.speech.tts.TextToSpeech
import android.util.Log
import java.util.Locale

class SpeechManager(context: Context) {
    private var tts: TextToSpeech? = null
    private var isInitialized = false

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                isInitialized = true
                tts?.setSpeechRate(0.9f)
            } else {
                Log.e("SpeechManager", "TTS initialization failed")
            }
        }
    }

    fun speakAmount(amount: Double, languageCode: String = "hi-IN") {
        if (!isInitialized || tts == null) return

        val textToSpeak = if (languageCode.startsWith("hi", ignoreCase = true)) {
            tts?.language = Locale("hi", "IN")
            NumberToWords.toWordsHindi(amount)
        } else if (languageCode.contains("IN", ignoreCase = true)) {
            tts?.language = Locale("en", "IN")
            NumberToWords.toWordsEnglish(amount)
        } else {
            tts?.language = Locale.US
            NumberToWords.toWordsEnglish(amount)
        }

        if (textToSpeak.isNotBlank()) {
            tts?.stop()
            tts?.speak(textToSpeak, TextToSpeech.QUEUE_FLUSH, null, "AmountUtteranceId")
        }
    }

    fun stop() {
        tts?.stop()
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
    }
}
