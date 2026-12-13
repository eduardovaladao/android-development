package com.androiddevelopment.app.data.repository

import com.androiddevelopment.app.domain.model.AuthError
import com.androiddevelopment.app.domain.model.AuthUser
import com.androiddevelopment.app.domain.repository.AuthRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class FirebaseAuthRepository @Inject constructor(
    private val auth: FirebaseAuth,
) : AuthRepository {

    override val currentUserFlow: Flow<AuthUser?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            trySend(firebaseAuth.currentUser?.toAuthUser())
        }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    override suspend fun signIn(email: String, password: String): Result<AuthUser> = safeAuth {
        val user = auth.signInWithEmailAndPassword(email, password).await().user
            ?: throw AuthError.Unknown("Usuário não retornado")
        user.toAuthUser()
    }

    override suspend fun signUp(
        email: String,
        password: String,
        displayName: String?,
    ): Result<AuthUser> = safeAuth {
        val user = auth.createUserWithEmailAndPassword(email, password).await().user
            ?: throw AuthError.Unknown("Usuário não retornado")

        val name = displayName ?: email.substringBefore('@')
        user.updateProfile(
            UserProfileChangeRequest.Builder().setDisplayName(name).build()
        ).await()

        user.toAuthUser().copy(displayName = name)
    }

    override suspend fun signInAsGuest(displayName: String?): Result<AuthUser> = safeAuth {
        val user = auth.signInAnonymously().await().user
            ?: throw AuthError.Unknown("Usuário anônimo não retornado")

        if (!displayName.isNullOrBlank()) {
            val profileUpdates = UserProfileChangeRequest.Builder()
                .setDisplayName(displayName)
                .build()
            user.updateProfile(profileUpdates).await()
        }

        user.toAuthUser().copy(displayName = displayName ?: user.displayName)
    }

    override suspend fun signOut() {
        auth.signOut()
    }

    private suspend fun <T> safeAuth(block: suspend () -> T): Result<T> = try {
        Result.success(block())
    } catch (e: FirebaseAuthException) {
        Result.failure(e.toAuthError())
    } catch (e: AuthError) {
        Result.failure(e)
    } catch (e: Exception) {
        Result.failure(AuthError.Unknown(e.message))
    }

    private fun FirebaseAuthException.toAuthError(): AuthError = when (errorCode) {
        "ERROR_INVALID_EMAIL"        -> AuthError.InvalidEmail
        "ERROR_WRONG_PASSWORD"       -> AuthError.WrongPassword
        "ERROR_INVALID_CREDENTIAL"   -> AuthError.WrongPassword
        "ERROR_USER_NOT_FOUND"       -> AuthError.UserNotFound
        "ERROR_EMAIL_ALREADY_IN_USE" -> AuthError.EmailAlreadyInUse
        "ERROR_WEAK_PASSWORD"        -> AuthError.WeakPassword
        "ERROR_NETWORK_REQUEST_FAILED" -> AuthError.NetworkError
        "ERROR_TOO_MANY_REQUESTS"    -> AuthError.TooManyRequests
        else                         -> AuthError.Unknown(errorCode)
    }

    private fun FirebaseUser.toAuthUser() = AuthUser(
        uid = uid,
        email = email,
        displayName = displayName,
        isAnonymous = isAnonymous,
    )
}