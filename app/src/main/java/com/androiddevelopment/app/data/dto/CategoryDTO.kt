package com.androiddevelopment.app.data.dto

import com.google.firebase.firestore.DocumentId

data class CategoryDto(
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val criteria: List<CriterionDto> = emptyList()
)