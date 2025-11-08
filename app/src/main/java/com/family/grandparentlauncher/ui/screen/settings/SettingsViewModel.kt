package com.family.grandparentlauncher.ui.screen.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.family.grandparentlauncher.util.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsDataStore: SettingsDataStore,
    private val voiceFeedbackManager: VoiceFeedbackManager,
    private val settingsApplierService: SettingsApplierService
) : ViewModel() {

    // Voice Settings
    private val _voiceFeedbackEnabled = MutableStateFlow(settingsDataStore.isVoiceFeedbackEnabled())
    val voiceFeedbackEnabled: StateFlow<Boolean> = _voiceFeedbackEnabled.asStateFlow()

    private val _speechRate = MutableStateFlow(settingsDataStore.getSpeechRate())
    val speechRate: StateFlow<Float> = _speechRate.asStateFlow()

    private val _voiceVolume = MutableStateFlow(settingsDataStore.getVoiceVolume())
    val voiceVolume: StateFlow<Int> = _voiceVolume.asStateFlow()

    // Display Settings
    private val _fontSize = MutableStateFlow(settingsDataStore.getFontSize())
    val fontSize: StateFlow<FontSize> = _fontSize.asStateFlow()

    private val _buttonSize = MutableStateFlow(settingsDataStore.getButtonSize())
    val buttonSize: StateFlow<ButtonSize> = _buttonSize.asStateFlow()

    private val _highContrastEnabled = MutableStateFlow(settingsDataStore.isHighContrastEnabled())
    val highContrastEnabled: StateFlow<Boolean> = _highContrastEnabled.asStateFlow()

    // Kiosk Mode Settings
    private val _autoStartKioskEnabled = MutableStateFlow(settingsDataStore.isAutoStartKioskEnabled())
    val autoStartKioskEnabled: StateFlow<Boolean> = _autoStartKioskEnabled.asStateFlow()

    private val _kioskExitTimeout = MutableStateFlow(settingsDataStore.getKioskExitTimeout())
    val kioskExitTimeout: StateFlow<Int> = _kioskExitTimeout.asStateFlow()

    // Emergency Settings
    private val _emergencyContactName = MutableStateFlow(settingsDataStore.getEmergencyContactName())
    val emergencyContactName: StateFlow<String> = _emergencyContactName.asStateFlow()

    private val _emergencyContactNumber = MutableStateFlow(settingsDataStore.getEmergencyContactNumber())
    val emergencyContactNumber: StateFlow<String> = _emergencyContactNumber.asStateFlow()

    private val _emergencyButtonEnabled = MutableStateFlow(settingsDataStore.isEmergencyButtonEnabled())
    val emergencyButtonEnabled: StateFlow<Boolean> = _emergencyButtonEnabled.asStateFlow()

    // WhatsApp Settings
    private val _whatsappIntegrationEnabled = MutableStateFlow(settingsDataStore.isWhatsAppIntegrationEnabled())
    val whatsappIntegrationEnabled: StateFlow<Boolean> = _whatsappIntegrationEnabled.asStateFlow()

    // System Settings
    private val _screenTimeout = MutableStateFlow(settingsDataStore.getScreenTimeout())
    val screenTimeout: StateFlow<ScreenTimeout> = _screenTimeout.asStateFlow()

    private val _darkModeEnabled = MutableStateFlow(settingsDataStore.isDarkModeEnabled())
    val darkModeEnabled: StateFlow<Boolean> = _darkModeEnabled.asStateFlow()

    // Security Settings State
    private val _pinEnabled = MutableStateFlow(settingsDataStore.isPINEnabled())
    val pinEnabled: StateFlow<Boolean> = _pinEnabled.asStateFlow()

    private val _volumeKeysDisabled = MutableStateFlow(settingsDataStore.isVolumeKeysDisabled())
    val volumeKeysDisabled: StateFlow<Boolean> = _volumeKeysDisabled.asStateFlow()

    // Voice Settings Functions
    fun setVoiceFeedbackEnabled(enabled: Boolean) {
        settingsDataStore.setVoiceFeedbackEnabled(enabled)
        _voiceFeedbackEnabled.value = enabled
        settingsApplierService.applyVoiceSettings()
    }

    fun setSpeechRate(rate: Int) {
        settingsDataStore.setSpeechRate(rate)
        _speechRate.value = rate / 100f
        settingsApplierService.applyVoiceSettings()
    }

    fun setVoiceVolume(volume: Int) {
        settingsDataStore.setVoiceVolume(volume)
        _voiceVolume.value = volume
        settingsApplierService.applyVoiceSettings()
    }

    // Display Settings Functions
    fun setFontSize(fontSize: FontSize, activity: android.app.Activity? = null) {
        settingsDataStore.setFontSize(fontSize)
        _fontSize.value = fontSize
        activity?.let { settingsApplierService.applyDisplaySettings(it) }
    }

    fun setButtonSize(buttonSize: ButtonSize, activity: android.app.Activity? = null) {
        settingsDataStore.setButtonSize(buttonSize)
        _buttonSize.value = buttonSize
        activity?.let { settingsApplierService.applyDisplaySettings(it) }
    }

    fun setHighContrastEnabled(enabled: Boolean, activity: android.app.Activity? = null) {
        settingsDataStore.setHighContrastEnabled(enabled)
        _highContrastEnabled.value = enabled
        activity?.let { settingsApplierService.applyDisplaySettings(it) }
    }

    // Kiosk Mode Settings Functions
    fun setAutoStartKioskEnabled(enabled: Boolean) {
        settingsDataStore.setAutoStartKioskEnabled(enabled)
        _autoStartKioskEnabled.value = enabled
    }

    fun setKioskExitTimeout(minutes: Int) {
        settingsDataStore.setKioskExitTimeout(minutes)
        _kioskExitTimeout.value = minutes
    }

    // Emergency Settings Functions
    fun setEmergencyContactName(name: String) {
        settingsDataStore.setEmergencyContactName(name)
        _emergencyContactName.value = name
    }

    fun setEmergencyContactNumber(number: String) {
        settingsDataStore.setEmergencyContactNumber(number)
        _emergencyContactNumber.value = number
    }

    fun setEmergencyButtonEnabled(enabled: Boolean) {
        settingsDataStore.setEmergencyButtonEnabled(enabled)
        _emergencyButtonEnabled.value = enabled
    }

    // WhatsApp Settings Functions
    fun setWhatsAppIntegrationEnabled(enabled: Boolean) {
        settingsDataStore.setWhatsAppIntegrationEnabled(enabled)
        _whatsappIntegrationEnabled.value = enabled
    }

    // System Settings Functions
    fun setScreenTimeout(timeout: ScreenTimeout, activity: android.app.Activity? = null) {
        settingsDataStore.setScreenTimeout(timeout)
        _screenTimeout.value = timeout
        settingsApplierService.applyScreenTimeout(activity)
    }

    fun setDarkModeEnabled(enabled: Boolean, activity: android.app.Activity? = null) {
        val oldValue = _darkModeEnabled.value
        settingsDataStore.setDarkModeEnabled(enabled)
        _darkModeEnabled.value = enabled

        // Restart activity to apply theme change
        if (oldValue != enabled && activity != null) {
            activity.recreate()
        }
    }

    // Security Settings Functions
    fun setPINEnabled(enabled: Boolean) {
        settingsDataStore.setPINEnabled(enabled)
        _pinEnabled.value = enabled
    }

    fun setPINCode(pinCode: String) {
        settingsDataStore.setPINCode(pinCode)
    }

    fun setVolumeKeysDisabled(disabled: Boolean) {
        settingsDataStore.setVolumeKeysDisabled(disabled)
        _volumeKeysDisabled.value = disabled
    }

    // Utility function to test voice feedback
    fun testVoiceFeedback() {
        viewModelScope.launch {
            voiceFeedbackManager.speak("Voice feedback test")
        }
    }
}
