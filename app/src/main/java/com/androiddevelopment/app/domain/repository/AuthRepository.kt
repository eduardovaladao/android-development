package com.androiddevelopment.app.domain.repository

import com.androiddevelopment.app.domain.model.AuthUser
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    /** Emite sempre que o estado de auth mudar (login, logout, sessão restaurada). */
    val currentUserFlow: Flow<AuthUser?>

    suspend fun signIn(email: String, password: String): Result<AuthUser>
    suspend fun signUp(email: String, password: String, displayName: String? = null): Result<AuthUser>
    suspend fun signInAsGuest(displayName: String? = null): Result<AuthUser>
    suspend fun signOut()
}