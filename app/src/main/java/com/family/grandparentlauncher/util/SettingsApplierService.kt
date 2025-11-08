package com.family.grandparentlauncher.util

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.Log
import android.view.WindowManager
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsApplierService @Inject constructor(
    private val context: Context,
    private val settingsDataStore: SettingsDataStore
) {

    private val TAG = "SettingsApplierService"

    /**
     * Applies all current settings to the system and UI
     */
    fun applyAllSettings(activity: Activity? = null) {
        applyScreenTimeout()
        applyDisplaySettings(activity)
        applyVoiceSettings()
        applyKioskSettings()
    }

    /**
     * Applies screen timeout setting to the system
     */
    fun applyScreenTimeout(activity: Activity? = null) {
        try {
            if (!hasWriteSettingsPermission()) {
                Log.w(TAG, "WRITE_SETTINGS permission not granted, cannot set screen timeout")
                // Try to request permission if activity is available
                activity?.let { requestWriteSettingsPermission(it) }
                return
            }

            val timeoutValue = getScreenTimeoutValue(settingsDataStore.getScreenTimeout())
            val result = Settings.System.putInt(
                context.contentResolver,
                Settings.System.SCREEN_OFF_TIMEOUT,
                timeoutValue
            )

            if (result) {
                Log.d(TAG, "Screen timeout set to $timeoutValue ms successfully")
            } else {
                Log.w(TAG, "Failed to set screen timeout - system may not allow this setting")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to apply screen timeout setting", e)
        }
    }

    /**
     * Applies display settings to the current activity
     */
    fun applyDisplaySettings(activity: Activity?) {
        activity?.let { act ->
            try {
                applyFontSize(act)
                applyButtonSize(act)
                applyHighContrast(act)
                Log.d(TAG, "Display settings applied")
            } catch (e: Exception) {
                Log.e(TAG, "Failed to apply display settings", e)
            }
        }
    }

    /**
     * Applies voice settings (already handled by VoiceFeedbackManager)
     */
    fun applyVoiceSettings() {
        // Voice settings are automatically applied by VoiceFeedbackManager
        // when setVoiceFeedbackEnabled/setSpeechRate/setVoiceVolume are called
        Log.d(TAG, "Voice settings are handled by VoiceFeedbackManager")
    }

    /**
     * Applies kiosk mode settings (handled elsewhere in the app)
     */
    fun applyKioskSettings() {
        // Kiosk settings are applied by the app's main logic
        Log.d(TAG, "Kiosk settings are handled by app main logic")
    }

    /**
     * Applies theme settings (handled by activity recreation)
     */
    fun applyThemeSettings() {
        // Theme changes require activity recreation to take effect
        // This is handled in the SettingsViewModel when dark mode changes
        Log.d(TAG, "Theme settings are applied via activity recreation")
    }

    /**
     * Checks if the app has WRITE_SETTINGS permission
     */
    fun hasWriteSettingsPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Settings.System.canWrite(context)
        } else {
            true // Permission not required before M
        }
    }

    /**
     * Requests WRITE_SETTINGS permission from user
     */
    fun requestWriteSettingsPermission(activity: Activity) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !hasWriteSettingsPermission()) {
                val intent = Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS).apply {
                    data = Uri.parse("package:${context.packageName}")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                activity.startActivity(intent)
                Log.d(TAG, "Requested WRITE_SETTINGS permission from user")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to request WRITE_SETTINGS permission: ${e.message}", e)
        }
    }

    // Private helper methods

    private fun getScreenTimeoutValue(timeout: ScreenTimeout): Int {
        return when (timeout) {
            ScreenTimeout.ONE_MINUTE -> 60 * 1000 // 1 minute
            ScreenTimeout.FIVE_MINUTES -> 5 * 60 * 1000 // 5 minutes
            ScreenTimeout.TEN_MINUTES -> 10 * 60 * 1000 // 10 minutes
            ScreenTimeout.THIRTY_MINUTES -> 30 * 60 * 1000 // 30 minutes
            ScreenTimeout.NEVER -> Int.MAX_VALUE // Never (maximum possible)
        }
    }

    private fun applyFontSize(activity: Activity) {
        val fontSize = settingsDataStore.getFontSize()
        val scaleFactor = when (fontSize) {
            FontSize.SMALL -> 0.8f
            FontSize.MEDIUM -> 1.0f
            FontSize.LARGE -> 1.2f
            FontSize.EXTRA_LARGE -> 1.4f
        }

        // Apply font scale to the activity's resources
        try {
            // Create new configuration with updated font scale
            val configuration = Configuration(activity.resources.configuration)
            configuration.fontScale = scaleFactor

            // For font scaling to take effect properly, we need to update the configuration
            // and potentially recreate the activity
            @Suppress("DEPRECATION")
            activity.resources.updateConfiguration(configuration, activity.resources.displayMetrics)

            Log.d(TAG, "Font size applied: $fontSize (scale: $scaleFactor)")
            Log.i(TAG, "Font scaling applied - some UI elements may need activity recreation for full effect")

        } catch (e: Exception) {
            Log.e(TAG, "Failed to apply font size: ${e.message}", e)
        }
    }

    private fun applyButtonSize(activity: Activity) {
        // Button size changes would need to be applied to individual UI components
        // This is handled in the Compose UI by reacting to the settings state
        val buttonSize = settingsDataStore.getButtonSize()
        Log.d(TAG, "Button size setting stored: $buttonSize (UI components should react to this)")
        // Note: Button size changes are applied in the Compose UI by observing the settings state
    }

    private fun applyHighContrast(activity: Activity) {
        val highContrast = settingsDataStore.isHighContrastEnabled()
        if (highContrast) {
            // Apply high contrast theme
            // This requires activity recreation to apply theme changes
            Log.d(TAG, "High contrast mode enabled - activity recreation may be needed")
        } else {
            Log.d(TAG, "High contrast mode disabled")
        }
        // Note: High contrast theme changes require activity recreation
    }
}
