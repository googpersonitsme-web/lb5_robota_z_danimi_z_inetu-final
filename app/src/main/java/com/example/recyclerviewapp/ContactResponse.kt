package com.example.recyclerviewapp

import com.google.gson.annotations.SerializedName

data class ContactResponse(
    @SerializedName("id")
    val id: Int = 0,

    @SerializedName("name")
    val name: String,

    @SerializedName("phone")
    val phone: String,

    @SerializedName("email")
    val email: String? = null
)

fun ContactResponse.toContact(): Contact {
    return Contact(
        id = 0,
        name = this.name,
        phone = this.phone,
        email = this.email
    )
}