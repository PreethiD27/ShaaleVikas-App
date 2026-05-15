package com.shaalevikas.app.data

import com.google.firebase.firestore.DocumentId

data class Pledge(
    @DocumentId val id: String = "",
    val needId: String = "",
    val donorName: String = "",
    val amount: Double = 0.0,
    val date: Long = System.currentTimeMillis()
)
