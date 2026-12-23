package com.example.kkkfishing1.data.model

data class UserProfile(
    val uid: String,
    val email: String,
    val nickname: String,
    val authProvider: AuthProvider
)
