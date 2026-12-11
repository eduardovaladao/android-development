package com.androiddevelopment.app.data.dto

import com.google.firebase.firestore.DocumentId

data class ProductDto(
    val id: String = "",
    val name: String = "",
    val manufacturer: String = "",
    val model: String = ""
)