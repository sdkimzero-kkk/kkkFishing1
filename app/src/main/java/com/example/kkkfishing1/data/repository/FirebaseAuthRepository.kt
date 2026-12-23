package com.example.kkkfishing1.data.repository

import android.content.Context
import com.example.kkkfishing1.data.model.AuthProvider
import com.example.kkkfishing1.data.model.UserProfile
import com.example.kkkfishing1.domain.AuthValidator
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import com.google.firebase.auth.userProfileChangeRequest
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class FirebaseAuthRepository(
    context: Context
) : AuthRepository {

    private val appContext = context.applicationContext

    @Volatile
    private var isMutatingProfile: Boolean = false

    private val isFirebaseInitialized: Boolean
        get() = FirebaseApp.getApps(appContext).isNotEmpty()

    private val auth: FirebaseAuth?
        get() = if (isFirebaseInitialized) Firebase.auth else null

    private val firestore: FirebaseFirestore?
        get() = if (isFirebaseInitialized) Firebase.firestore else null

    override val currentUser: Flow<UserProfile?>
        get() {
            val firebaseAuth = auth ?: return flowOf(null)
            return callbackFlow {
                val listener = FirebaseAuth.AuthStateListener { state ->
                    val user = state.currentUser
                    if (user == null) {
                        trySend(null)
                    } else if (!isMutatingProfile) {
                        launch {
                            trySend(loadOrBuildUserProfile(user))
                        }
                    }
                }
                firebaseAuth.addAuthStateListener(listener)
                awaitClose { firebaseAuth.removeAuthStateListener(listener) }
            }
        }

    override suspend fun signUpWithEmail(
        nickname: String,
        email: String,
        password: String
    ): AuthResult<UserProfile> {
        val firebaseAuth = auth ?: return AuthResult.Failure(AuthError.FIREBASE_NOT_CONFIGURED)
        val trimmedNickname = nickname.trim()
        val trimmedEmail = email.trim()

        isMutatingProfile = true
        return try {
            val result = firebaseAuth
                .createUserWithEmailAndPassword(trimmedEmail, password)
                .await()
            val firebaseUser = result.user ?: return AuthResult.Failure(AuthError.UNKNOWN)

            runCatching {
                val profileUpdates = userProfileChangeRequest {
                    displayName = trimmedNickname
                }
                firebaseUser.updateProfile(profileUpdates).await()
            }

            val profile = UserProfile(
                uid = firebaseUser.uid,
                email = firebaseUser.email ?: trimmedEmail,
                nickname = trimmedNickname,
                authProvider = AuthProvider.EMAIL
            )
            runCatching { saveUserProfile(profile) }
            AuthResult.Success(profile)
        } catch (e: Exception) {
            AuthResult.Failure(mapException(e))
        } finally {
            isMutatingProfile = false
        }
    }

    override suspend fun signInWithEmail(
        email: String,
        password: String
    ): AuthResult<UserProfile> {
        val firebaseAuth = auth ?: return AuthResult.Failure(AuthError.FIREBASE_NOT_CONFIGURED)

        return try {
            val result = firebaseAuth
                .signInWithEmailAndPassword(email.trim(), password)
                .await()
            val firebaseUser = result.user ?: return AuthResult.Failure(AuthError.UNKNOWN)
            val profile = loadOrBuildUserProfile(firebaseUser)
            AuthResult.Success(profile)
        } catch (e: Exception) {
            AuthResult.Failure(mapException(e))
        }
    }

    override suspend fun signInWithGoogleIdToken(idToken: String): AuthResult<UserProfile> {
        val firebaseAuth = auth ?: return AuthResult.Failure(AuthError.FIREBASE_NOT_CONFIGURED)

        isMutatingProfile = true
        return try {
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            val result = firebaseAuth.signInWithCredential(credential).await()
            val firebaseUser = result.user ?: return AuthResult.Failure(AuthError.GOOGLE_SIGN_IN_FAILED)
            val profile = ensureGoogleProfile(firebaseUser)
            AuthResult.Success(profile)
        } catch (e: Exception) {
            AuthResult.Failure(mapException(e))
        } finally {
            isMutatingProfile = false
        }
    }

    override suspend fun sendPasswordResetEmail(email: String): AuthResult<Unit> {
        val firebaseAuth = auth ?: return AuthResult.Failure(AuthError.FIREBASE_NOT_CONFIGURED)

        return try {
            firebaseAuth.sendPasswordResetEmail(email.trim()).await()
            AuthResult.Success(Unit)
        } catch (e: Exception) {
            AuthResult.Failure(mapException(e))
        }
    }

    override suspend fun signOut(): AuthResult<Unit> {
        val firebaseAuth = auth ?: return AuthResult.Success(Unit)
        return try {
            firebaseAuth.signOut()
            AuthResult.Success(Unit)
        } catch (e: Exception) {
            AuthResult.Failure(mapException(e))
        }
    }

    private suspend fun loadOrBuildUserProfile(firebaseUser: FirebaseUser): UserProfile {
        val db = firestore
        val defaultProvider = resolveProvider(firebaseUser)
        val fallbackNickname = AuthValidator.normalizeGoogleDisplayName(firebaseUser.displayName)
        val fallbackEmail = firebaseUser.email.orEmpty()

        if (db == null) {
            return UserProfile(
                uid = firebaseUser.uid,
                email = fallbackEmail,
                nickname = fallbackNickname,
                authProvider = defaultProvider
            )
        }

        return try {
            val snapshot = db.collection(USERS_COLLECTION).document(firebaseUser.uid).get().await()
            if (snapshot.exists()) {
                UserProfile(
                    uid = firebaseUser.uid,
                    email = snapshot.getString(FIELD_EMAIL) ?: fallbackEmail,
                    nickname = snapshot.getString(FIELD_NICKNAME) ?: fallbackNickname,
                    authProvider = AuthProvider.fromFirestore(snapshot.getString(FIELD_AUTH_PROVIDER))
                )
            } else {
                val created = UserProfile(
                    uid = firebaseUser.uid,
                    email = fallbackEmail,
                    nickname = fallbackNickname,
                    authProvider = defaultProvider
                )
                runCatching { saveUserProfile(created) }
                created
            }
        } catch (_: Exception) {
            UserProfile(
                uid = firebaseUser.uid,
                email = fallbackEmail,
                nickname = fallbackNickname,
                authProvider = defaultProvider
            )
        }
    }

    private suspend fun ensureGoogleProfile(firebaseUser: FirebaseUser): UserProfile {
        val db = firestore
        val normalizedNickname = AuthValidator.normalizeGoogleDisplayName(firebaseUser.displayName)
        val email = firebaseUser.email.orEmpty()

        if (db == null) {
            return UserProfile(
                uid = firebaseUser.uid,
                email = email,
                nickname = normalizedNickname,
                authProvider = AuthProvider.GOOGLE
            )
        }

        val docRef = db.collection(USERS_COLLECTION).document(firebaseUser.uid)
        val snapshot = runCatching { docRef.get().await() }.getOrNull()
        return if (snapshot != null && snapshot.exists()) {
            UserProfile(
                uid = firebaseUser.uid,
                email = snapshot.getString(FIELD_EMAIL) ?: email,
                nickname = snapshot.getString(FIELD_NICKNAME) ?: normalizedNickname,
                authProvider = AuthProvider.fromFirestore(snapshot.getString(FIELD_AUTH_PROVIDER))
            )
        } else {
            val newProfile = UserProfile(
                uid = firebaseUser.uid,
                email = email,
                nickname = normalizedNickname,
                authProvider = AuthProvider.GOOGLE
            )
            runCatching { saveUserProfile(newProfile) }
            newProfile
        }
    }

    private suspend fun saveUserProfile(profile: UserProfile) {
        val db = firestore ?: return
        val payload = hashMapOf(
            FIELD_UID to profile.uid,
            FIELD_EMAIL to profile.email,
            FIELD_NICKNAME to profile.nickname,
            FIELD_AUTH_PROVIDER to profile.authProvider.firestoreValue,
            FIELD_CREATED_AT to FieldValue.serverTimestamp(),
            FIELD_UPDATED_AT to FieldValue.serverTimestamp()
        )
        db.collection(USERS_COLLECTION)
            .document(profile.uid)
            .set(payload)
            .await()
    }

    private fun resolveProvider(firebaseUser: FirebaseUser): AuthProvider {
        val hasGoogle = firebaseUser.providerData.any {
            it.providerId == GoogleAuthProvider.PROVIDER_ID
        }
        return if (hasGoogle) AuthProvider.GOOGLE else AuthProvider.EMAIL
    }

    private fun mapException(error: Exception): AuthError {
        return when (error) {
            is FirebaseAuthUserCollisionException -> AuthError.EMAIL_ALREADY_IN_USE
            is FirebaseAuthInvalidCredentialsException,
            is FirebaseAuthInvalidUserException -> AuthError.INVALID_CREDENTIALS
            is FirebaseNetworkException -> AuthError.NETWORK_ERROR
            else -> AuthError.UNKNOWN
        }
    }

    companion object {
        private const val USERS_COLLECTION = "users"
        private const val FIELD_UID = "uid"
        private const val FIELD_EMAIL = "email"
        private const val FIELD_NICKNAME = "nickname"
        private const val FIELD_AUTH_PROVIDER = "authProvider"
        private const val FIELD_CREATED_AT = "createdAt"
        private const val FIELD_UPDATED_AT = "updatedAt"
    }
}
