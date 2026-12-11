package com.androiddevelopment.app.domain.model

data class FirebaseUser(
    val uid: String,
    val email: String?,
    val displayName: String?,
    val isAnonymous: Boolean,
)