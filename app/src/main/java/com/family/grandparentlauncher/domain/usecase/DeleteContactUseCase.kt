package com.family.grandparentlauncher.domain.usecase

import com.family.grandparentlauncher.data.model.Contact
import com.family.grandparentlauncher.data.repository.ContactRepository
import com.family.grandparentlauncher.data.repository.Result
import javax.inject.Inject

class DeleteContactUseCase @Inject constructor(
    private val repository: ContactRepository
) {
    suspend operator fun invoke(contact: Contact): Result<Unit> {
        return repository.deleteContact(contact)
    }
}

