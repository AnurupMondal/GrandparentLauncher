package com.family.grandparentlauncher.ui.screen.contacts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.family.grandparentlauncher.data.model.Contact
import com.family.grandparentlauncher.data.repository.ContactRepository
import com.family.grandparentlauncher.domain.usecase.AddContactUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddEditContactViewModel @Inject constructor(
    private val addContactUseCase: AddContactUseCase,
    private val repository: ContactRepository
) : ViewModel() {
    
    val name = MutableStateFlow("")
    val phoneNumber = MutableStateFlow("")
    val photoUri = MutableStateFlow<String?>(null)
    
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()
    
    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()
    
    fun loadContact(contactId: Int) {
        viewModelScope.launch {
            when (val result = repository.getContactById(contactId)) {
                is com.family.grandparentlauncher.data.repository.Result.Success -> {
                    result.data?.let { contact ->
                        name.value = contact.name
                        phoneNumber.value = contact.phoneNumber
                        photoUri.value = contact.photoUri
                    }
                }
                is com.family.grandparentlauncher.data.repository.Result.Error -> {
                    _errorMessage.value = result.message
                }
            }
        }
    }
    
    fun saveContact(onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isSaving.value = true
            _errorMessage.value = null
            
            val contact = Contact(
                name = name.value.trim(),
                phoneNumber = phoneNumber.value.trim(),
                photoUri = photoUri.value
            )
            
            when (val result = addContactUseCase(contact)) {
                is com.family.grandparentlauncher.data.repository.Result.Success -> {
                    _isSaving.value = false
                    onSuccess()
                }
                is com.family.grandparentlauncher.data.repository.Result.Error -> {
                    _isSaving.value = false
                    _errorMessage.value = result.message
                }
            }
        }
    }
    
    fun setPhotoUri(uri: String?) {
        photoUri.value = uri
    }
}

