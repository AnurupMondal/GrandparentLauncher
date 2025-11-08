package com.family.grandparentlauncher

import android.content.Context
import android.speech.tts.TextToSpeech
import android.util.Log
import java.util.Locale
import javax.inject.Singleton

/**
 * Singleton manager for TextToSpeech to ensure proper lifecycle management
 * and prevent resource leaks.
 */
@Singleton
object TextToSpeechManager {

    private const val TAG = "TextToSpeechManager"
    private var textToSpeech: TextToSpeech? = null
    private var isInitialized = false

    /**
     * Initialize the TextToSpeech engine.
     * Should be called from Application.onCreate()
     */
    fun initialize(context: Context) {
        if (isInitialized) {
            Log.d(TAG, "TTS already initialized")
            return
        }

        textToSpeech = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                isInitialized = true
                val result = textToSpeech?.setLanguage(Locale.getDefault())
                if (result == TextToSpeech.LANG_MISSING_DATA ||
                    result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    Log.w(TAG, "TTS language not fully supported, using default")
                    // Try to set to English as fallback
                    textToSpeech?.setLanguage(Locale.ENGLISH)
                } else {
                    Log.d(TAG, "TTS initialized successfully")
                }
            } else {
                Log.e(TAG, "TTS initialization failed")
            }
        }
    }

    /**
     * Get the TextToSpeech instance for speaking text.
     * Returns null if not initialized or initialization failed.
     */
    fun getTextToSpeech(): TextToSpeech? {
        return if (isInitialized) textToSpeech else null
    }

    /**
     * Speak the given text using TextToSpeech.
     */
    fun speak(text: String, queueMode: Int = TextToSpeech.QUEUE_FLUSH) {
        textToSpeech?.speak(text, queueMode, null, null)
    }

    /**
     * Check if TextToSpeech is ready and available.
     */
    fun isReady(): Boolean {
        return isInitialized && textToSpeech != null
    }

    /**
     * Shutdown the TextToSpeech engine and release resources.
     * Should be called from Application.onTerminate()
     */
    fun shutdown() {
        textToSpeech?.apply {
            stop()
            shutdown()
            Log.d(TAG, "TTS shutdown completed")
        }
        textToSpeech = null
        isInitialized = false
    }
}
