package com.example.recyclerviewapp

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: ContactAdapter
    private lateinit var database: AppDatabase
    private lateinit var repository: ContactRepository
    private lateinit var fabRefresh: FloatingActionButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Ініціалізація БД та Repository
        database = AppDatabase.getDatabase(this)
        repository = ContactRepository(
            contactDao = database.contactDao(),
            apiService = RetrofitClient.apiService
        )

        setupRecyclerView()
        setupFabButton()
        observeContacts()

        // Завантажити дані при першому запуску
        loadContactsFromApi()
    }

    private fun setupRecyclerView() {
        recyclerView = findViewById(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)

        adapter = ContactAdapter(
            onContactClick = { contact -> showContactInfo(contact) },
            onContactLongClick = { contact -> showDeleteDialog(contact) }
        )
        recyclerView.adapter = adapter
    }

    private fun setupFabButton() {
        fabRefresh = findViewById(R.id.fabAddContact)
        fabRefresh.setOnClickListener {
            loadContactsFromApi()
        }
    }

    private fun observeContacts() {
        lifecycleScope.launch {
            repository.getAllContacts().collect { contacts ->
                val items = mutableListOf<ListItem>()
                items.add(Header("Мої контакти (${contacts.size})"))
                items.addAll(contacts)
                adapter.submitList(items)
            }
        }
    }

    private fun loadContactsFromApi() {
        lifecycleScope.launch {
            try {
                Toast.makeText(
                    this@MainActivity,
                    "Завантаження даних...",
                    Toast.LENGTH_SHORT
                ).show()

                repository.refreshContacts()

                Toast.makeText(
                    this@MainActivity,
                    "Дані оновлено!",
                    Toast.LENGTH_SHORT
                ).show()

            } catch (e: Exception) {
                Toast.makeText(
                    this@MainActivity,
                    "Помилка: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun showContactInfo(contact: Contact) {
        val message = """
            Ім'я: ${contact.name}
            Телефон: ${contact.phone}
            Email: ${contact.email ?: "Не вказано"}
        """.trimIndent()

        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun showDeleteDialog(contact: Contact) {
        AlertDialog.Builder(this)
            .setTitle("Видалити контакт?")
            .setMessage("Ви дійсно хочете видалити ${contact.name}?")
            .setPositiveButton("Видалити") { _, _ ->
                deleteContact(contact)
            }
            .setNegativeButton("Скасувати", null)
            .show()
    }

    private fun deleteContact(contact: Contact) {
        lifecycleScope.launch {
            repository.deleteContact(contact)
            Toast.makeText(
                this@MainActivity,
                "Контакт видалено",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}