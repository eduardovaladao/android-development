package com.androiddevelopment.app.data.dto

import com.google.firebase.firestore.DocumentId

data class CriterionDto(
    val id: String = "",
    val name: String = "",
    val unit: String = "",
    val description: String = "",
    val type: String = ""
)