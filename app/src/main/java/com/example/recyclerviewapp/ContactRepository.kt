package com.example.recyclerviewapp

import kotlinx.coroutines.flow.Flow

class ContactRepository(
    private val contactDao: ContactDao,
    private val apiService: ContactApiService
) {

    fun getAllContacts(): Flow<List<Contact>> {
        return contactDao.getAllContacts()
    }

    suspend fun refreshContacts() {
        try {

            val contactsFromApi = apiService.getContacts()
            val contacts = contactsFromApi.map { it.toContact() }
            contactDao.insertContacts(contacts)

        } catch (e: Exception) {

            e.printStackTrace()
            throw e
        }
    }

    suspend fun insertContact(contact: Contact) {
        contactDao.insertContact(contact)
    }

    suspend fun deleteContact(contact: Contact) {
        contactDao.deleteContact(contact)
    }
}