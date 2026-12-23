package com.example.kkkfishing1.data.model

enum class AuthProvider(val firestoreValue: String) {
    EMAIL("email"),
    GOOGLE("google");

    companion object {
        fun fromFirestore(value: String?): AuthProvider {
            return when (value?.lowercase()) {
                GOOGLE.firestoreValue -> GOOGLE
                else -> EMAIL
            }
        }
    }
}
