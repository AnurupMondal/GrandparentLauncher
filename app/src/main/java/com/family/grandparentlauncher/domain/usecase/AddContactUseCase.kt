package com.family.grandparentlauncher.domain.usecase

import com.family.grandparentlauncher.data.model.Contact
import com.family.grandparentlauncher.data.repository.ContactRepository
import com.family.grandparentlauncher.data.repository.Result
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class AddContactUseCase @Inject constructor(
    private val repository: ContactRepository
) {
    suspend operator fun invoke(contact: Contact): Result<Unit> {
        // Validate contact data
        if (contact.name.isBlank()) {
            return Result.Error("Name cannot be empty")
        }
        
        if (contact.phoneNumber.isBlank()) {
            return Result.Error("Phone number cannot be empty")
        }
        
        // Validate phone number format (basic validation)
        val phoneRegex = Regex("^[+]?[0-9]{10,15}$")
        val cleanedPhone = contact.phoneNumber.replace("\\s|-|\\(|\\)".toRegex(), "")
        if (!phoneRegex.matches(cleanedPhone)) {
            return Result.Error("Invalid phone number format")
        }
        
        // Get current max display order
        val contacts = repository.getAllContacts()
        val maxOrder = contacts.first().maxOfOrNull { it.displayOrder } ?: 0
        
        val contactWithOrder = contact.copy(
            phoneNumber = cleanedPhone,
            displayOrder = maxOrder + 1
        )
        
        return when (val result = repository.addContact(contactWithOrder)) {
            is Result.Success -> Result.Success(Unit)
            is Result.Error -> result
        }
    }
}

