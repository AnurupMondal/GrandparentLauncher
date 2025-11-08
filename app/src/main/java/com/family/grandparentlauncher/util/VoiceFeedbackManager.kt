package com.family.grandparentlauncher.util

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.family.grandparentlauncher.TextToSpeechManager
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VoiceFeedbackManager @Inject constructor(
    private val context: Context
) {

    private val prefs: SharedPreferences by lazy {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }
    
    fun speak(text: String) {
        if (!isEnabled()) {
            return
        }

        if (!TextToSpeechManager.isReady()) {
            Log.w(TAG, "TTS not ready, skipping speech")
            return
        }

        TextToSpeechManager.speak(text)
    }
    
    fun isEnabled(): Boolean {
        return prefs.getBoolean(PREF_VOICE_FEEDBACK_ENABLED, true)
    }
    
    fun setEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(PREF_VOICE_FEEDBACK_ENABLED, enabled).apply()
    }
    
    companion object {
        private const val TAG = "VoiceFeedbackManager"
        private const val PREFS_NAME = "voice_feedback_prefs"
        private const val PREF_VOICE_FEEDBACK_ENABLED = "voice_feedback_enabled"
    }
}

