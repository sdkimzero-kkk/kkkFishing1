package com.example.kkkfishing1.domain

object AuthValidator {
    private const val MIN_NICKNAME_LENGTH = 2
    private const val MAX_NICKNAME_LENGTH = 15
    private const val MIN_PASSWORD_LENGTH = 6
    private const val MAX_EMAIL_LENGTH = 254
    private const val DEFAULT_GOOGLE_NICKNAME = "낚시인"

    private val EMAIL_REGEX = Regex(
        pattern = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    )

    enum class ValidationError {
        INVALID_NICKNAME,
        INVALID_EMAIL,
        PASSWORD_TOO_SHORT,
        PASSWORD_MISMATCH
    }

    fun isValidEmail(email: String): Boolean {
        val trimmed = email.trim()
        return trimmed.length in 3..MAX_EMAIL_LENGTH && EMAIL_REGEX.matches(trimmed)
    }

    fun isValidPassword(password: String): Boolean {
        return password.length >= MIN_PASSWORD_LENGTH
    }

    fun isValidNickname(nickname: String): Boolean {
        val trimmed = nickname.trim()
        return trimmed.length in MIN_NICKNAME_LENGTH..MAX_NICKNAME_LENGTH
    }

    fun validateLogin(email: String, password: String): ValidationError? {
        if (!isValidEmail(email)) return ValidationError.INVALID_EMAIL
        if (!isValidPassword(password)) return ValidationError.PASSWORD_TOO_SHORT
        return null
    }

    fun validateSignUp(
        nickname: String,
        email: String,
        password: String,
        confirmPassword: String
    ): ValidationError? {
        if (!isValidNickname(nickname)) return ValidationError.INVALID_NICKNAME
        if (!isValidEmail(email)) return ValidationError.INVALID_EMAIL
        if (!isValidPassword(password)) return ValidationError.PASSWORD_TOO_SHORT
        if (password != confirmPassword) return ValidationError.PASSWORD_MISMATCH
        return null
    }

    fun normalizeGoogleDisplayName(displayName: String?): String {
        val cleaned = displayName
            ?.trim()
            ?.replace(Regex("\\s+"), " ")
            .orEmpty()

        if (cleaned.length < MIN_NICKNAME_LENGTH) {
            return DEFAULT_GOOGLE_NICKNAME
        }
        val truncated = cleaned.take(MAX_NICKNAME_LENGTH).trim()
        return if (truncated.length < MIN_NICKNAME_LENGTH) {
            DEFAULT_GOOGLE_NICKNAME
        } else {
            truncated
        }
    }
}
