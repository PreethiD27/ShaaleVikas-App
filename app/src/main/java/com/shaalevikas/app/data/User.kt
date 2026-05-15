package com.shaalevikas.app.data

import com.google.firebase.firestore.DocumentId

data class User(
    @DocumentId val id: String = "",
    val userId: String = "",
    val role: String = "alumni", // "headmaster" or "alumni"
    val name: String = "",
    val password:  String = "",
    val batch: String = "",
    val phone: String = ""
)
