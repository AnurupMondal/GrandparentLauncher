package com.family.grandparentlauncher.util

import android.content.Context
import android.content.SharedPreferences
import androidx.annotation.IntRange
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsDataStore @Inject constructor(
    private val context: Context,
    private val voiceFeedbackManager: VoiceFeedbackManager
) {

    private val prefs: SharedPreferences by lazy {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    // Voice Settings
    fun isVoiceFeedbackEnabled(): Boolean {
        return voiceFeedbackManager.isEnabled()
    }

    fun setVoiceFeedbackEnabled(enabled: Boolean) {
        voiceFeedbackManager.setEnabled(enabled)
    }

    fun getSpeechRate(): Float {
        return prefs.getFloat(PREF_SPEECH_RATE, DEFAULT_SPEECH_RATE)
    }

    fun setSpeechRate(@IntRange(from = 25, to = 400) rate: Int) {
        prefs.edit().putFloat(PREF_SPEECH_RATE, rate / 100f).apply()
    }

    fun getVoiceVolume(): Int {
        return prefs.getInt(PREF_VOICE_VOLUME, DEFAULT_VOICE_VOLUME)
    }

    fun setVoiceVolume(volume: Int) {
        prefs.edit().putInt(PREF_VOICE_VOLUME, volume).apply()
    }

    // Display Settings
    fun getFontSize(): FontSize {
        val value = prefs.getString(PREF_FONT_SIZE, FontSize.MEDIUM.name)
        return try {
            FontSize.valueOf(value ?: FontSize.MEDIUM.name)
        } catch (e: IllegalArgumentException) {
            FontSize.MEDIUM
        }
    }

    fun setFontSize(fontSize: FontSize) {
        prefs.edit().putString(PREF_FONT_SIZE, fontSize.name).apply()
    }

    fun getButtonSize(): ButtonSize {
        val value = prefs.getString(PREF_BUTTON_SIZE, ButtonSize.MEDIUM.name)
        return try {
            ButtonSize.valueOf(value ?: ButtonSize.MEDIUM.name)
        } catch (e: IllegalArgumentException) {
            ButtonSize.MEDIUM
        }
    }

    fun setButtonSize(buttonSize: ButtonSize) {
        prefs.edit().putString(PREF_BUTTON_SIZE, buttonSize.name).apply()
    }

    fun isHighContrastEnabled(): Boolean {
        return prefs.getBoolean(PREF_HIGH_CONTRAST, false)
    }

    fun setHighContrastEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(PREF_HIGH_CONTRAST, enabled).apply()
    }

    // Kiosk Mode Settings
    fun isAutoStartKioskEnabled(): Boolean {
        return prefs.getBoolean(PREF_AUTO_START_KIOSK, true)
    }

    fun setAutoStartKioskEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(PREF_AUTO_START_KIOSK, enabled).apply()
    }

    fun getKioskExitTimeout(): Int { // in minutes
        return prefs.getInt(PREF_KIOSK_EXIT_TIMEOUT, DEFAULT_KIOSK_EXIT_TIMEOUT)
    }

    fun setKioskExitTimeout(minutes: Int) {
        prefs.edit().putInt(PREF_KIOSK_EXIT_TIMEOUT, minutes).apply()
    }

    // Emergency Settings
    fun getEmergencyContactName(): String {
        return prefs.getString(PREF_EMERGENCY_CONTACT_NAME, "") ?: ""
    }

    fun setEmergencyContactName(name: String) {
        prefs.edit().putString(PREF_EMERGENCY_CONTACT_NAME, name).apply()
    }

    fun getEmergencyContactNumber(): String {
        return prefs.getString(PREF_EMERGENCY_CONTACT_NUMBER, "") ?: ""
    }

    fun setEmergencyContactNumber(number: String) {
        prefs.edit().putString(PREF_EMERGENCY_CONTACT_NUMBER, number).apply()
    }

    fun isEmergencyButtonEnabled(): Boolean {
        return prefs.getBoolean(PREF_EMERGENCY_BUTTON_ENABLED, true)
    }

    fun setEmergencyButtonEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(PREF_EMERGENCY_BUTTON_ENABLED, enabled).apply()
    }

    // WhatsApp Settings
    fun isWhatsAppIntegrationEnabled(): Boolean {
        return prefs.getBoolean(PREF_WHATSAPP_INTEGRATION_ENABLED, true)
    }

    fun setWhatsAppIntegrationEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(PREF_WHATSAPP_INTEGRATION_ENABLED, enabled).apply()
    }

    // System Settings
    fun getScreenTimeout(): ScreenTimeout {
        val value = prefs.getString(PREF_SCREEN_TIMEOUT, ScreenTimeout.NEVER.name)
        return try {
            ScreenTimeout.valueOf(value ?: ScreenTimeout.NEVER.name)
        } catch (e: IllegalArgumentException) {
            ScreenTimeout.NEVER
        }
    }

    fun setScreenTimeout(timeout: ScreenTimeout) {
        prefs.edit().putString(PREF_SCREEN_TIMEOUT, timeout.name).apply()
    }

    fun isDarkModeEnabled(): Boolean {
        return prefs.getBoolean(PREF_DARK_MODE, false)
    }

    fun setDarkModeEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(PREF_DARK_MODE, enabled).apply()
    }

    // Security Settings
    fun isPINEnabled(): Boolean {
        return prefs.getBoolean(PREF_PIN_ENABLED, false)
    }

    fun setPINEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(PREF_PIN_ENABLED, enabled).apply()
    }

    fun hasPIN(): Boolean {
        return prefs.getString(PREF_PIN_CODE, null) != null
    }

    fun setPINCode(pinCode: String) {
        prefs.edit().putString(PREF_PIN_CODE, pinCode).apply()
    }

    fun getPINCode(): String? {
        return prefs.getString(PREF_PIN_CODE, null)
    }

    fun isVolumeKeysDisabled(): Boolean {
        return prefs.getBoolean(PREF_VOLUME_KEYS_DISABLED, false)
    }

    fun setVolumeKeysDisabled(disabled: Boolean) {
        prefs.edit().putBoolean(PREF_VOLUME_KEYS_DISABLED, disabled).apply()
    }

    companion object {
        private const val PREFS_NAME = "app_settings"

        // Voice Settings
        private const val PREF_SPEECH_RATE = "speech_rate"
        private const val PREF_VOICE_VOLUME = "voice_volume"
        private const val DEFAULT_SPEECH_RATE = 1.0f
        private const val DEFAULT_VOICE_VOLUME = 80

        // Display Settings
        private const val PREF_FONT_SIZE = "font_size"
        private const val PREF_BUTTON_SIZE = "button_size"
        private const val PREF_HIGH_CONTRAST = "high_contrast"

        // Kiosk Mode Settings
        private const val PREF_AUTO_START_KIOSK = "auto_start_kiosk"
        private const val PREF_KIOSK_EXIT_TIMEOUT = "kiosk_exit_timeout"
        private const val DEFAULT_KIOSK_EXIT_TIMEOUT = 30 // 30 minutes

        // Emergency Settings
        private const val PREF_EMERGENCY_CONTACT_NAME = "emergency_contact_name"
        private const val PREF_EMERGENCY_CONTACT_NUMBER = "emergency_contact_number"
        private const val PREF_EMERGENCY_BUTTON_ENABLED = "emergency_button_enabled"

        // WhatsApp Settings
        private const val PREF_WHATSAPP_INTEGRATION_ENABLED = "whatsapp_integration_enabled"

    // System Settings
    private const val PREF_SCREEN_TIMEOUT = "screen_timeout"
    private const val PREF_DARK_MODE = "dark_mode"

    // Security Settings
    private const val PREF_PIN_ENABLED = "pin_enabled"
    private const val PREF_PIN_CODE = "pin_code"
    private const val PREF_VOLUME_KEYS_DISABLED = "volume_keys_disabled"
    }
}

enum class FontSize {
    SMALL, MEDIUM, LARGE, EXTRA_LARGE
}

enum class ButtonSize {
    SMALL, MEDIUM, LARGE, EXTRA_LARGE
}

enum class ScreenTimeout {
    ONE_MINUTE, FIVE_MINUTES, TEN_MINUTES, THIRTY_MINUTES, NEVER
}
