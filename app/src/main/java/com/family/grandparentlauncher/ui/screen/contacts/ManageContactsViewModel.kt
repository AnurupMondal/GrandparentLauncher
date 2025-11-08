package com.family.grandparentlauncher.ui.screen.contacts

import android.content.Context
import android.provider.ContactsContract
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.family.grandparentlauncher.data.model.Contact
import com.family.grandparentlauncher.domain.usecase.AddContactUseCase
import com.family.grandparentlauncher.domain.usecase.DeleteContactUseCase
import com.family.grandparentlauncher.domain.usecase.GetContactsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DeviceContact(
    val id: Long,
    val name: String,
    val phoneNumber: String,
    val photoUri: String?,
    val isSelected: Boolean = false
)

sealed class UiState {
    object Idle : UiState()
    object Loading : UiState()
    object Success : UiState()
    data class Error(val message: String) : UiState()
}

@HiltViewModel
class ManageContactsViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val getContactsUseCase: GetContactsUseCase,
    private val deleteContactUseCase: DeleteContactUseCase,
    private val addContactUseCase: AddContactUseCase
) : ViewModel() {
    
    private val _contacts = MutableStateFlow<List<Contact>>(emptyList())
    val contacts: StateFlow<List<Contact>> = _contacts.asStateFlow()

    private val _deviceContacts = MutableStateFlow<List<DeviceContact>>(emptyList())
    val deviceContacts: StateFlow<List<DeviceContact>> = _deviceContacts.asStateFlow()

    private val _uiState = MutableStateFlow<UiState>(UiState.Idle)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private val _showContactSelector = MutableStateFlow<Boolean>(false)
    val showContactSelector: StateFlow<Boolean> = _showContactSelector.asStateFlow()

    private val _searchQuery = MutableStateFlow<String>("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _bulkSelectionMode = MutableStateFlow<Boolean>(false)
    val bulkSelectionMode: StateFlow<Boolean> = _bulkSelectionMode.asStateFlow()

    private val _selectedContactsForDeletion = MutableStateFlow<Set<Int>>(emptySet())
    val selectedContactsForDeletion: StateFlow<Set<Int>> = _selectedContactsForDeletion.asStateFlow()
    
    init {
        loadContacts()
    }
    
    private fun loadContacts() {
        viewModelScope.launch {
            getContactsUseCase()
                .catch { e ->
                    _uiState.value = UiState.Error("Error loading contacts: ${e.message}")
                }
                .collect { contactList ->
                    _contacts.value = contactList
                }
        }
    }
    
    fun deleteContact(contact: Contact) {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            when (val result = deleteContactUseCase(contact)) {
                is com.family.grandparentlauncher.data.repository.Result.Success -> {
                    _uiState.value = UiState.Success
                }
                is com.family.grandparentlauncher.data.repository.Result.Error -> {
                    _uiState.value = UiState.Error(result.message)
                }
            }
        }
    }

    fun loadDeviceContactsForSelection(onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                _uiState.value = UiState.Loading

                // Query device contacts
                val contactsCursor = context.contentResolver.query(
                    ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                    arrayOf(
                        ContactsContract.CommonDataKinds.Phone.CONTACT_ID,
                        ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                        ContactsContract.CommonDataKinds.Phone.NUMBER,
                        ContactsContract.CommonDataKinds.Phone.PHOTO_URI
                    ),
                    null,
                    null,
                    ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " ASC"
                )

                contactsCursor?.use { cursor ->
                    val deviceContactsList = mutableListOf<DeviceContact>()

                    while (cursor.moveToNext()) {
                        val contactId = cursor.getLong(cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.CONTACT_ID))
                        val name = cursor.getString(cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME))
                        val phoneNumber = cursor.getString(cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.NUMBER))
                        val photoUri = cursor.getString(cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.PHOTO_URI))

                        // Clean phone number
                        val cleanPhoneNumber = phoneNumber.replace(Regex("[^0-9+]"), "")

                        // Create device contact
                        val deviceContact = DeviceContact(
                            id = contactId,
                            name = name,
                            phoneNumber = cleanPhoneNumber,
                            photoUri = photoUri,
                            isSelected = false
                        )

                        deviceContactsList.add(deviceContact)
                    }

                    _deviceContacts.value = deviceContactsList
                    _showContactSelector.value = true
                    _uiState.value = UiState.Success
                    onSuccess()
                } ?: run {
                    onError("Could not access device contacts")
                }

            } catch (e: Exception) {
                _uiState.value = UiState.Error("Failed to load contacts: ${e.message}")
                onError("Failed to load contacts: ${e.message}")
            }
        }
    }

    fun toggleContactSelection(contactId: Long) {
        val currentContacts = _deviceContacts.value
        val updatedContacts = currentContacts.map { contact ->
            if (contact.id == contactId) {
                contact.copy(isSelected = !contact.isSelected)
            } else {
                contact
            }
        }
        _deviceContacts.value = updatedContacts
    }

    fun selectAllContacts() {
        val currentContacts = _deviceContacts.value
        val allSelected = currentContacts.all { it.isSelected }
        val updatedContacts = currentContacts.map { contact ->
            contact.copy(isSelected = !allSelected)
        }
        _deviceContacts.value = updatedContacts
    }

    fun importSelectedContacts(onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                _uiState.value = UiState.Loading

                val selectedContacts = _deviceContacts.value.filter { it.isSelected }

                if (selectedContacts.isEmpty()) {
                    onError("No contacts selected")
                    return@launch
                }

                // Add selected contacts to database
                var successCount = 0
                selectedContacts.forEach { deviceContact ->
                    try {
                        val contact = Contact(
                            id = deviceContact.id.toInt(),
                            name = deviceContact.name,
                            phoneNumber = deviceContact.phoneNumber,
                            photoUri = deviceContact.photoUri
                        )

                        val result = addContactUseCase(contact)
                        if (result is com.family.grandparentlauncher.data.repository.Result.Success) {
                            successCount++
                        }
                    } catch (e: Exception) {
                        // Skip duplicates or other errors
                    }
                }

                _showContactSelector.value = false
                _deviceContacts.value = emptyList()
                _uiState.value = UiState.Success
                onSuccess()

            } catch (e: Exception) {
                _uiState.value = UiState.Error("Failed to import contacts: ${e.message}")
                onError("Failed to import contacts: ${e.message}")
            }
        }
    }

    fun cancelContactSelection() {
        _showContactSelector.value = false
        _deviceContacts.value = emptyList()
        _searchQuery.value = ""
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleBulkSelectionMode() {
        _bulkSelectionMode.value = !_bulkSelectionMode.value
        if (!_bulkSelectionMode.value) {
            // Clear selection when exiting bulk mode
            _selectedContactsForDeletion.value = emptySet()
        }
    }

    fun toggleContactSelectionForDeletion(contactId: Int) {
        val currentSelection = _selectedContactsForDeletion.value
        _selectedContactsForDeletion.value = if (currentSelection.contains(contactId)) {
            currentSelection - contactId
        } else {
            currentSelection + contactId
        }
    }

    fun selectAllContactsForDeletion() {
        _selectedContactsForDeletion.value = _contacts.value.map { it.id }.toSet()
    }

    fun deselectAllContactsForDeletion() {
        _selectedContactsForDeletion.value = emptySet()
    }

    fun bulkDeleteContacts(onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                _uiState.value = UiState.Loading

                val selectedIds = _selectedContactsForDeletion.value
                if (selectedIds.isEmpty()) {
                    onError("No contacts selected for deletion")
                    return@launch
                }

                val contactsToDelete = _contacts.value.filter { it.id in selectedIds }
                var successCount = 0

                contactsToDelete.forEach { contact ->
                    val result = deleteContactUseCase(contact)
                    if (result is com.family.grandparentlauncher.data.repository.Result.Success) {
                        successCount++
                    }
                }

                _selectedContactsForDeletion.value = emptySet()
                _bulkSelectionMode.value = false
                _uiState.value = UiState.Success
                onSuccess()

            } catch (e: Exception) {
                _uiState.value = UiState.Error("Failed to delete contacts: ${e.message}")
                onError("Failed to delete contacts: ${e.message}")
            }
        }
    }

    // Computed property that filters contacts based on search query
    val filteredDeviceContacts: StateFlow<List<DeviceContact>> = MutableStateFlow<List<DeviceContact>>(emptyList()).apply {
        viewModelScope.launch {
            combine(_deviceContacts, _searchQuery) { contacts, query ->
                if (query.isBlank()) {
                    contacts
                } else {
                    contacts.filter { contact ->
                        contact.name.contains(query, ignoreCase = true) ||
                        contact.phoneNumber.contains(query, ignoreCase = true)
                    }
                }
            }.collect { filtered ->
                this@apply.value = filtered
            }
        }
    }.asStateFlow()
}

