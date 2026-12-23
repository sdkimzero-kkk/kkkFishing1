package com.example.kkkfishing1.ui.auth

import com.example.kkkfishing1.R
import com.example.kkkfishing1.data.local.AuthPreferences
import com.example.kkkfishing1.data.model.AuthProvider
import com.example.kkkfishing1.data.model.UserProfile
import com.example.kkkfishing1.data.repository.AuthError
import com.example.kkkfishing1.data.repository.AuthRepository
import com.example.kkkfishing1.data.repository.AuthResult
import com.example.kkkfishing1.platform.GoogleSignInResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun signUpSuccessUpdatesCurrentUserAndCallsCallback() = runTest {
        val fakeRepo = FakeAuthRepository()
        val fakePrefs = FakeAuthPreferences()
        val viewModel = AuthViewModel(fakeRepo, fakePrefs)
        var succeeded = false

        viewModel.signUpWithEmail(
            nickname = "바다낚시왕",
            email = "angler@example.com",
            password = "password123",
            confirmPassword = "password123",
            onSuccess = { succeeded = true }
        )
        advanceUntilIdle()

        assertTrue(succeeded)
        assertFalse(viewModel.uiState.value.isLoading)
        assertNull(viewModel.uiState.value.errorMessageResId)
        assertEquals("바다낚시왕", viewModel.uiState.value.currentUser?.nickname)
        assertEquals(AuthProvider.EMAIL, viewModel.uiState.value.currentUser?.authProvider)
    }

    @Test
    fun signUpWithInvalidInputShowsValidationErrorWithoutCallingRepository() = runTest {
        val fakeRepo = FakeAuthRepository()
        val viewModel = AuthViewModel(fakeRepo, FakeAuthPreferences())

        viewModel.signUpWithEmail(
            nickname = "김",
            email = "angler@example.com",
            password = "password123",
            confirmPassword = "password123"
        )
        advanceUntilIdle()

        assertEquals(0, fakeRepo.signUpCallCount)
        assertEquals(R.string.error_nickname_invalid, viewModel.uiState.value.errorMessageResId)
    }

    @Test
    fun duplicateEmailMapsToKoreanErrorMessage() = runTest {
        val fakeRepo = FakeAuthRepository(
            nextError = AuthError.EMAIL_ALREADY_IN_USE
        )
        val viewModel = AuthViewModel(fakeRepo, FakeAuthPreferences())

        viewModel.signUpWithEmail(
            nickname = "갯바위",
            email = "dup@example.com",
            password = "password123",
            confirmPassword = "password123"
        )
        advanceUntilIdle()

        assertEquals(R.string.error_auth_email_in_use, viewModel.uiState.value.errorMessageResId)
        assertNull(viewModel.uiState.value.currentUser)
    }

    @Test
    fun googleSignInCancelClearsLoadingWithoutError() = runTest {
        val fakeRepo = FakeAuthRepository()
        val viewModel = AuthViewModel(fakeRepo, FakeAuthPreferences())

        viewModel.handleGoogleSignInResult(GoogleSignInResult.Cancelled)
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isLoading)
        assertNull(viewModel.uiState.value.errorMessageResId)
    }

    @Test
    fun googleSignInSuccessUpdatesCurrentUser() = runTest {
        val fakeRepo = FakeAuthRepository()
        val fakePrefs = FakeAuthPreferences()
        val viewModel = AuthViewModel(fakeRepo, fakePrefs)
        var succeeded = false

        viewModel.handleGoogleSignInResult(
            result = GoogleSignInResult.Success(idToken = "mock-id-token"),
            keepLoggedIn = false,
            onSuccess = { succeeded = true }
        )
        advanceUntilIdle()

        assertTrue(succeeded)
        assertEquals(AuthProvider.GOOGLE, viewModel.uiState.value.currentUser?.authProvider)
        assertFalse(fakePrefs.isKeepLoggedIn())
    }

    @Test
    fun emailLoginPersistsKeepLoggedInAndSaveEmailPreferences() = runTest {
        val fakeRepo = FakeAuthRepository()
        val fakePrefs = FakeAuthPreferences()
        val viewModel = AuthViewModel(fakeRepo, fakePrefs)

        viewModel.signInWithEmail(
            email = "  sea@fishing.kr  ",
            password = "password123",
            keepLoggedIn = false,
            saveEmail = true
        )
        advanceUntilIdle()

        assertFalse(fakePrefs.isKeepLoggedIn())
        assertTrue(fakePrefs.isSaveEmailEnabled())
        assertEquals("sea@fishing.kr", fakePrefs.getSavedEmail())
        assertEquals("sea@fishing.kr", viewModel.uiState.value.savedEmail)

        viewModel.signInWithEmail(
            email = "sea@fishing.kr",
            password = "password123",
            keepLoggedIn = true,
            saveEmail = false
        )
        advanceUntilIdle()

        assertTrue(fakePrefs.isKeepLoggedIn())
        assertFalse(fakePrefs.isSaveEmailEnabled())
        assertEquals("", fakePrefs.getSavedEmail())
    }

    @Test
    fun signOutClearsCurrentUser() = runTest {
        val fakeRepo = FakeAuthRepository()
        val viewModel = AuthViewModel(fakeRepo, FakeAuthPreferences())

        viewModel.signInWithEmail("angler@example.com", "password123")
        advanceUntilIdle()
        assertEquals("angler@example.com", viewModel.uiState.value.currentUser?.email)

        viewModel.signOut()
        advanceUntilIdle()

        assertNull(viewModel.uiState.value.currentUser)
        assertFalse(viewModel.uiState.value.isLoading)
    }

    private class FakeAuthPreferences : AuthPreferences {
        private var keep = true
        private var saveEmail = false
        private var email = ""

        override fun isKeepLoggedIn(): Boolean = keep
        override fun setKeepLoggedIn(keep: Boolean) { this.keep = keep }
        override fun isSaveEmailEnabled(): Boolean = saveEmail
        override fun getSavedEmail(): String = email
        override fun saveEmailPreference(enabled: Boolean, email: String) {
            this.saveEmail = enabled
            this.email = if (enabled) email.trim() else ""
        }
    }

    private class FakeAuthRepository(
        private val nextError: AuthError? = null
    ) : AuthRepository {
        private val state = MutableStateFlow<UserProfile?>(null)
        override val currentUser: Flow<UserProfile?> = state
        var signUpCallCount: Int = 0

        override suspend fun signUpWithEmail(
            nickname: String,
            email: String,
            password: String
        ): AuthResult<UserProfile> {
            signUpCallCount++
            if (nextError != null) return AuthResult.Failure(nextError)
            val profile = UserProfile("uid-1", email, nickname.trim(), AuthProvider.EMAIL)
            state.value = profile
            return AuthResult.Success(profile)
        }

        override suspend fun signInWithEmail(
            email: String,
            password: String
        ): AuthResult<UserProfile> {
            if (nextError != null) return AuthResult.Failure(nextError)
            val profile = UserProfile("uid-1", email, "낚시인", AuthProvider.EMAIL)
            state.value = profile
            return AuthResult.Success(profile)
        }

        override suspend fun signInWithGoogleIdToken(idToken: String): AuthResult<UserProfile> {
            if (nextError != null) return AuthResult.Failure(nextError)
            val profile = UserProfile("uid-g", "google@example.com", "구글낚시인", AuthProvider.GOOGLE)
            state.value = profile
            return AuthResult.Success(profile)
        }

        override suspend fun sendPasswordResetEmail(email: String): AuthResult<Unit> {
            if (nextError != null) return AuthResult.Failure(nextError)
            return AuthResult.Success(Unit)
        }

        override suspend fun signOut(): AuthResult<Unit> {
            state.value = null
            return AuthResult.Success(Unit)
        }
    }
}
