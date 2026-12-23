package com.example.kkkfishing1.ui.auth

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.kkkfishing1.R
import com.example.kkkfishing1.data.local.AuthPreferences
import com.example.kkkfishing1.data.model.UserProfile
import com.example.kkkfishing1.data.repository.AuthError
import com.example.kkkfishing1.data.repository.AuthRepository
import com.example.kkkfishing1.data.repository.AuthResult
import com.example.kkkfishing1.domain.AuthValidator
import com.example.kkkfishing1.platform.GoogleSignInResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val currentUser: UserProfile? = null,
    val isLoading: Boolean = false,
    @StringRes val errorMessageResId: Int? = null,
    @StringRes val infoMessageResId: Int? = null,
    val keepLoggedIn: Boolean = true,
    val saveEmailEnabled: Boolean = false,
    val savedEmail: String = ""
)

class AuthViewModel(
    private val authRepository: AuthRepository,
    private val authPreferences: AuthPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AuthUiState(
            keepLoggedIn = authPreferences.isKeepLoggedIn(),
            saveEmailEnabled = authPreferences.isSaveEmailEnabled(),
            savedEmail = authPreferences.getSavedEmail()
        )
    )
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            authRepository.currentUser.collect { profile ->
                _uiState.update { it.copy(currentUser = profile) }
            }
        }
    }

    fun signInWithEmail(
        email: String,
        password: String,
        keepLoggedIn: Boolean = true,
        saveEmail: Boolean = false,
        onSuccess: () -> Unit = {}
    ) {
        if (_uiState.value.isLoading) return

        val validationError = AuthValidator.validateLogin(email = email, password = password)
        if (validationError != null) {
            _uiState.update {
                it.copy(
                    errorMessageResId = mapValidationError(validationError),
                    infoMessageResId = null
                )
            }
            return
        }

        _uiState.update {
            it.copy(isLoading = true, errorMessageResId = null, infoMessageResId = null)
        }

        viewModelScope.launch {
            when (val result = authRepository.signInWithEmail(email, password)) {
                is AuthResult.Success -> {
                    val trimmedEmail = email.trim()
                    authPreferences.setKeepLoggedIn(keepLoggedIn)
                    authPreferences.saveEmailPreference(enabled = saveEmail, email = trimmedEmail)
                    _uiState.update {
                        it.copy(
                            currentUser = result.data,
                            isLoading = false,
                            errorMessageResId = null,
                            keepLoggedIn = keepLoggedIn,
                            saveEmailEnabled = saveEmail,
                            savedEmail = if (saveEmail) trimmedEmail else ""
                        )
                    }
                    onSuccess()
                }

                is AuthResult.Failure -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessageResId = mapAuthError(result.error)
                        )
                    }
                }
            }
        }
    }

    fun signUpWithEmail(
        nickname: String,
        email: String,
        password: String,
        confirmPassword: String,
        onSuccess: () -> Unit = {}
    ) {
        if (_uiState.value.isLoading) return

        val validationError = AuthValidator.validateSignUp(
            nickname = nickname,
            email = email,
            password = password,
            confirmPassword = confirmPassword
        )
        if (validationError != null) {
            _uiState.update {
                it.copy(
                    errorMessageResId = mapValidationError(validationError),
                    infoMessageResId = null
                )
            }
            return
        }

        _uiState.update {
            it.copy(isLoading = true, errorMessageResId = null, infoMessageResId = null)
        }

        viewModelScope.launch {
            when (val result = authRepository.signUpWithEmail(nickname, email, password)) {
                is AuthResult.Success -> {
                    authPreferences.setKeepLoggedIn(true)
                    _uiState.update {
                        it.copy(
                            currentUser = result.data,
                            isLoading = false,
                            errorMessageResId = null,
                            keepLoggedIn = true
                        )
                    }
                    onSuccess()
                }

                is AuthResult.Failure -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessageResId = mapAuthError(result.error)
                        )
                    }
                }
            }
        }
    }

    fun handleGoogleSignInResult(
        result: GoogleSignInResult,
        keepLoggedIn: Boolean = true,
        onSuccess: () -> Unit = {}
    ) {
        when (result) {
            GoogleSignInResult.Cancelled -> {
                _uiState.update { it.copy(isLoading = false) }
            }

            GoogleSignInResult.MissingWebClientId -> {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessageResId = R.string.error_auth_google_missing_client_id,
                        infoMessageResId = null
                    )
                }
            }

            GoogleSignInResult.NoCredential -> {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessageResId = R.string.error_auth_google_no_account,
                        infoMessageResId = null
                    )
                }
            }

            is GoogleSignInResult.Failed -> {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessageResId = R.string.error_auth_google_failed,
                        infoMessageResId = null
                    )
                }
            }

            is GoogleSignInResult.Success -> {
                signInWithGoogleIdToken(
                    idToken = result.idToken,
                    keepLoggedIn = keepLoggedIn,
                    onSuccess = onSuccess
                )
            }
        }
    }

    fun signInWithGoogleIdToken(
        idToken: String,
        keepLoggedIn: Boolean = true,
        onSuccess: () -> Unit = {}
    ) {
        if (_uiState.value.isLoading) return

        _uiState.update {
            it.copy(isLoading = true, errorMessageResId = null, infoMessageResId = null)
        }

        viewModelScope.launch {
            when (val result = authRepository.signInWithGoogleIdToken(idToken)) {
                is AuthResult.Success -> {
                    authPreferences.setKeepLoggedIn(keepLoggedIn)
                    _uiState.update {
                        it.copy(
                            currentUser = result.data,
                            isLoading = false,
                            errorMessageResId = null,
                            keepLoggedIn = keepLoggedIn
                        )
                    }
                    onSuccess()
                }

                is AuthResult.Failure -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessageResId = mapAuthError(result.error)
                        )
                    }
                }
            }
        }
    }

    fun sendPasswordReset(email: String) {
        if (_uiState.value.isLoading) return

        if (!AuthValidator.isValidEmail(email)) {
            _uiState.update {
                it.copy(
                    errorMessageResId = R.string.error_email_invalid,
                    infoMessageResId = null
                )
            }
            return
        }

        _uiState.update {
            it.copy(isLoading = true, errorMessageResId = null, infoMessageResId = null)
        }

        viewModelScope.launch {
            when (val result = authRepository.sendPasswordResetEmail(email)) {
                is AuthResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            infoMessageResId = R.string.reset_password_sent
                        )
                    }
                }

                is AuthResult.Failure -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessageResId = mapAuthError(result.error)
                        )
                    }
                }
            }
        }
    }

    fun signOut() {
        if (_uiState.value.isLoading) return

        _uiState.update {
            it.copy(isLoading = true, errorMessageResId = null, infoMessageResId = null)
        }

        viewModelScope.launch {
            when (val result = authRepository.signOut()) {
                is AuthResult.Success -> {
                    _uiState.update {
                        it.copy(
                            currentUser = null,
                            isLoading = false,
                            errorMessageResId = null
                        )
                    }
                }

                is AuthResult.Failure -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessageResId = mapAuthError(result.error)
                        )
                    }
                }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessageResId = null, infoMessageResId = null) }
    }

    @StringRes
    private fun mapValidationError(error: AuthValidator.ValidationError): Int {
        return when (error) {
            AuthValidator.ValidationError.INVALID_NICKNAME -> R.string.error_nickname_invalid
            AuthValidator.ValidationError.INVALID_EMAIL -> R.string.error_email_invalid
            AuthValidator.ValidationError.PASSWORD_TOO_SHORT -> R.string.error_password_too_short
            AuthValidator.ValidationError.PASSWORD_MISMATCH -> R.string.error_password_mismatch
        }
    }

    @StringRes
    private fun mapAuthError(error: AuthError): Int {
        return when (error) {
            AuthError.INVALID_CREDENTIALS -> R.string.error_auth_invalid_credentials
            AuthError.EMAIL_ALREADY_IN_USE -> R.string.error_auth_email_in_use
            AuthError.NETWORK_ERROR -> R.string.error_auth_network
            AuthError.FIREBASE_NOT_CONFIGURED -> R.string.error_auth_firebase_not_configured
            AuthError.GOOGLE_SIGN_IN_FAILED -> R.string.error_auth_google_failed
            AuthError.UNKNOWN -> R.string.error_auth_unknown
        }
    }

    companion object {
        fun provideFactory(
            authRepository: AuthRepository,
            authPreferences: AuthPreferences
        ): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return AuthViewModel(
                        authRepository = authRepository,
                        authPreferences = authPreferences
                    ) as T
                }
            }
        }
    }
}
