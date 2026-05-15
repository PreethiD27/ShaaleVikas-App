package com.shaalevikas.app.data

import com.google.firebase.firestore.DocumentId

data class Need(
    @DocumentId val id: String = "",
    val title: String = "",
    val category: String = "Infrastructure",
    val description: String = "",
    val targetCost: Double = 0.0,
    val currentFunds: Double = 0.0,
    val status: String = "Open",
    val beforePhotoUrl: String? = null,
    val afterPhotoUrl: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
