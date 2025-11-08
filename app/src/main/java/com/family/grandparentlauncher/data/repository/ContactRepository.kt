package com.family.grandparentlauncher.data.repository

import com.family.grandparentlauncher.data.local.ContactDao
import com.family.grandparentlauncher.data.model.Contact
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

sealed class Result<out T> {
    data class Success<out T>(val data: T) : Result<T>()
    data class Error(val message: String) : Result<Nothing>()
}

@Singleton
class ContactRepository @Inject constructor(
    private val contactDao: ContactDao
) {
    
    fun getAllContacts(): Flow<List<Contact>> {
        return contactDao.getAllContacts()
            .flowOn(Dispatchers.IO)
    }
    
    suspend fun getContactById(id: Int): Result<Contact> {
        return try {
            val contact = withContext(Dispatchers.IO) {
                contactDao.getContactById(id)
            }
            if (contact != null) {
                Result.Success(contact)
            } else {
                Result.Error("Contact not found")
            }
        } catch (e: Exception) {
            Result.Error("Error fetching contact: ${e.message}")
        }
    }
    
    suspend fun addContact(contact: Contact): Result<Long> {
        return try {
            val id = withContext(Dispatchers.IO) {
                contactDao.insertContact(contact)
            }
            Result.Success(id)
        } catch (e: Exception) {
            Result.Error("Error adding contact: ${e.message}")
        }
    }
    
    suspend fun updateContact(contact: Contact): Result<Unit> {
        return try {
            val updatedContact = contact.copy(updatedAt = System.currentTimeMillis())
            withContext(Dispatchers.IO) {
                contactDao.updateContact(updatedContact)
            }
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error("Error updating contact: ${e.message}")
        }
    }
    
    suspend fun deleteContact(contact: Contact): Result<Unit> {
        return try {
            withContext(Dispatchers.IO) {
                contactDao.deleteContact(contact)
            }
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error("Error deleting contact: ${e.message}")
        }
    }
    
    suspend fun deleteAllContacts(): Result<Unit> {
        return try {
            withContext(Dispatchers.IO) {
                contactDao.deleteAllContacts()
            }
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error("Error deleting all contacts: ${e.message}")
        }
    }
}

