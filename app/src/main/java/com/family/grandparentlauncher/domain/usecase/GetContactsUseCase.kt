package com.family.grandparentlauncher.domain.usecase

import com.family.grandparentlauncher.data.model.Contact
import com.family.grandparentlauncher.data.repository.ContactRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetContactsUseCase @Inject constructor(
    private val repository: ContactRepository
) {
    operator fun invoke(): Flow<List<Contact>> {
        return repository.getAllContacts()
    }
}

