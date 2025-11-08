package com.family.grandparentlauncher

import android.app.Application
import android.util.Log
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class GrandparentLauncherApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        // Initialize TextToSpeech manager
        TextToSpeechManager.initialize(this)

        // Set up global exception handler for crash reporting (optional)
        setupGlobalExceptionHandler()

        // Configure strict mode for development builds
        // Note: BuildConfig.DEBUG check removed for simplicity
        android.os.StrictMode.setThreadPolicy(
            android.os.StrictMode.ThreadPolicy.Builder()
                .detectAll()
                .penaltyLog()
                .build()
        )
    }

    override fun onTerminate() {
        super.onTerminate()
        // Ensure TTS is properly shut down when app terminates
        TextToSpeechManager.shutdown()
    }

    private fun setupGlobalExceptionHandler() {
        val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, exception ->
            Log.e("GrandparentLauncherApp", "Uncaught exception", exception)
            // Here you could send crash reports to analytics service
            defaultHandler?.uncaughtException(thread, exception)
        }
    }
}
