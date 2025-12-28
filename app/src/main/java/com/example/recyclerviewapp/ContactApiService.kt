package com.example.recyclerviewapp

import retrofit2.http.GET

interface ContactApiService {

    @GET("users")
    suspend fun getContacts(): List<ContactResponse>
}