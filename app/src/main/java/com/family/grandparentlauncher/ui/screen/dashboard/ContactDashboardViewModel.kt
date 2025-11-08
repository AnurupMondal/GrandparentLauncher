package com.family.grandparentlauncher.ui.screen.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.family.grandparentlauncher.data.model.Contact
import com.family.grandparentlauncher.domain.usecase.GetContactsUseCase
import com.family.grandparentlauncher.domain.usecase.MakeCallUseCase
import com.family.grandparentlauncher.util.AuthenticationManager
import com.family.grandparentlauncher.util.MissedCallStore
import com.family.grandparentlauncher.util.SettingsDataStore
import com.family.grandparentlauncher.util.VoiceFeedbackManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ContactDashboardViewModel @Inject constructor(
    private val getContactsUseCase: GetContactsUseCase,
    private val makeCallUseCase: MakeCallUseCase,
    private val voiceFeedbackManager: VoiceFeedbackManager,
    private val authenticationManager: AuthenticationManager,
    private val settingsDataStore: SettingsDataStore,
    @dagger.hilt.android.qualifiers.ApplicationContext private val context: android.content.Context
) : ViewModel() {
    
    private val _contacts = MutableStateFlow<List<Contact>>(emptyList())
    val contacts: StateFlow<List<Contact>> = _contacts.asStateFlow()
    
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()
    
    init {
        loadContacts()
    }
    
    private fun loadContacts() {
        viewModelScope.launch {
            getContactsUseCase()
                .catch { e ->
                    _errorMessage.value = "Error loading contacts: ${e.message}"
                }
                .collect { contactList ->
                    _contacts.value = contactList
                }
        }
    }
    
    fun onContactClicked(contact: Contact) {
        viewModelScope.launch {
            // Clear missed call for this contact
            MissedCallStore.clearMissedCall(context, contact.phoneNumber)

            // Provide voice feedback
            voiceFeedbackManager.speak("Calling ${contact.name}")

            // Make the call
            when (val result = makeCallUseCase(contact.phoneNumber)) {
                is com.family.grandparentlauncher.data.repository.Result.Success -> {
                    // Call initiated successfully
                }
                is com.family.grandparentlauncher.data.repository.Result.Error -> {
                    _errorMessage.value = result.message
                }
            }
        }
    }
    
    fun requestAdminAccess(
        activity: androidx.fragment.app.FragmentActivity,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        authenticationManager.authenticate(activity, settingsDataStore, onSuccess, onError)
    }
    
    fun clearError() {
        _errorMessage.value = null
    }

    fun isPINEnabled(): Boolean {
        return settingsDataStore.isPINEnabled()
    }

    fun hasPIN(): Boolean {
        return settingsDataStore.hasPIN()
    }

    fun verifyPIN(enteredPin: String): Boolean {
        return authenticationManager.verifyEnteredPIN(enteredPin, settingsDataStore)
    }

    // Settings access methods
    fun getFontSize(): com.family.grandparentlauncher.util.FontSize {
        return settingsDataStore.getFontSize()
    }

    fun getButtonSize(): com.family.grandparentlauncher.util.ButtonSize {
        return settingsDataStore.getButtonSize()
    }

    // Emergency button functionality
    fun isEmergencyButtonEnabled(): Boolean {
        return settingsDataStore.isEmergencyButtonEnabled()
    }

    fun isWhatsAppIntegrationEnabled(): Boolean {
        return settingsDataStore.isWhatsAppIntegrationEnabled()
    }

    fun getEmergencyContactName(): String {
        return settingsDataStore.getEmergencyContactName()
    }

    fun getEmergencyContactNumber(): String {
        return settingsDataStore.getEmergencyContactNumber()
    }

    fun onEmergencyButtonClicked() {
        viewModelScope.launch {
            try {
                val contactName = getEmergencyContactName()
                val contactNumber = getEmergencyContactNumber()

                if (contactNumber.isNotBlank()) {
                    // Provide voice feedback
                    val feedbackText = if (contactName.isNotBlank()) {
                        "Emergency call to $contactName"
                    } else {
                        "Emergency call"
                    }
                    voiceFeedbackManager.speak(feedbackText)

                    // Make the emergency call
                    when (val result = makeCallUseCase(contactNumber)) {
                        is com.family.grandparentlauncher.data.repository.Result.Success -> {
                            // Emergency call initiated successfully
                            android.util.Log.d("EmergencyButton", "Emergency call initiated successfully")
                        }
                        is com.family.grandparentlauncher.data.repository.Result.Error -> {
                            val errorMsg = "Emergency call failed: ${result.message}"
                            _errorMessage.value = errorMsg
                            android.util.Log.e("EmergencyButton", errorMsg)
                        }
                    }
                } else {
                    val errorMsg = "Emergency contact number not configured"
                    _errorMessage.value = errorMsg
                    voiceFeedbackManager.speak("Emergency contact not configured")
                    android.util.Log.w("EmergencyButton", errorMsg)
                }
            } catch (e: Exception) {
                val errorMsg = "Emergency call error: ${e.message}"
                _errorMessage.value = errorMsg
                android.util.Log.e("EmergencyButton", errorMsg, e)
            }
        }
    }

    fun getMissedCallCount(contact: Contact): Int {
        return MissedCallStore.getMissedCallCount(context, contact.phoneNumber)
    }
}

