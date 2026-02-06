package com.expresspublishing.app.utils

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.*

class SpeechManager(context: Context) {
    private var textToSpeech: TextToSpeech? = null
    private var isInitialized = false
    
    init {
        textToSpeech = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                isInitialized = true
            }
        }
    }
    
    fun speak(text: String, language: String) {
        if (!isInitialized) return
        
        textToSpeech?.stop()
        
        val locale = when (language) {
            "ru-RU" -> Locale("ru", "RU")
            "en-US" -> Locale.US
            else -> Locale.US
        }
        
        textToSpeech?.language = locale
        textToSpeech?.setSpeechRate(0.8f)
        textToSpeech?.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
    }
    
    fun shutdown() {
        textToSpeech?.stop()
        textToSpeech?.shutdown()
    }
    
    companion object {
        @Volatile
        private var INSTANCE: SpeechManager? = null
        
        fun getInstance(context: Context): SpeechManager {
            return INSTANCE ?: synchronized(this) {
                val instance = SpeechManager(context.applicationContext)
                INSTANCE = instance
                instance
            }
        }
    }
}
