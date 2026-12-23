package com.example.kkkfishing1.data.repository

import com.example.kkkfishing1.data.model.UserProfile
import kotlinx.coroutines.flow.Flow

enum class AuthError {
    INVALID_CREDENTIALS,
    EMAIL_ALREADY_IN_USE,
    NETWORK_ERROR,
    FIREBASE_NOT_CONFIGURED,
    GOOGLE_SIGN_IN_FAILED,
    UNKNOWN
}

sealed interface AuthResult<out T> {
    data class Success<T>(val data: T) : AuthResult<T>
    data class Failure(val error: AuthError) : AuthResult<Nothing>
}

interface AuthRepository {
    val currentUser: Flow<UserProfile?>

    suspend fun signUpWithEmail(
        nickname: String,
        email: String,
        password: String
    ): AuthResult<UserProfile>

    suspend fun signInWithEmail(
        email: String,
        password: String
    ): AuthResult<UserProfile>

    suspend fun signInWithGoogleIdToken(idToken: String): AuthResult<UserProfile>

    suspend fun sendPasswordResetEmail(email: String): AuthResult<Unit>

    suspend fun signOut(): AuthResult<Unit>
}
