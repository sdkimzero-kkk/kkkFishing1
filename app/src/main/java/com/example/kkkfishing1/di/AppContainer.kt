package com.example.kkkfishing1.di

import android.content.Context
import com.example.kkkfishing1.data.local.AuthPreferences
import com.example.kkkfishing1.data.local.FavoritesPreferences
import com.example.kkkfishing1.data.local.SharedPrefsAuthPreferences
import com.example.kkkfishing1.data.local.SharedPrefsFavoritesPreferences
import com.example.kkkfishing1.data.repository.AuthRepository
import com.example.kkkfishing1.data.repository.CommunityRepository
import com.example.kkkfishing1.data.repository.FirebaseAuthRepository
import com.example.kkkfishing1.data.repository.FirebaseCommunityRepository
import com.example.kkkfishing1.data.repository.FirebasePromoRepository
import com.example.kkkfishing1.data.repository.PromoRepository
import com.example.kkkfishing1.platform.ExifPhotoLocationExtractor
import com.example.kkkfishing1.platform.FusedGpsLocationProvider
import com.example.kkkfishing1.platform.GoogleSignInHelper
import com.example.kkkfishing1.platform.GpsLocationProvider
import com.example.kkkfishing1.platform.PhotoCompressor
import com.example.kkkfishing1.platform.PhotoLocationExtractor
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.auth

interface AppContainer {
    val authPreferences: AuthPreferences
    val favoritesPreferences: FavoritesPreferences
    val authRepository: AuthRepository
    val communityRepository: CommunityRepository
    val promoRepository: PromoRepository
    val photoLocationExtractor: PhotoLocationExtractor
    val gpsLocationProvider: GpsLocationProvider
    val googleSignInHelper: GoogleSignInHelper
    fun applyColdStartSessionPolicy()
}

class DefaultAppContainer(context: Context) : AppContainer {
    private val appContext = context.applicationContext

    private val photoCompressor: PhotoCompressor by lazy {
        PhotoCompressor(appContext)
    }

    override val authPreferences: AuthPreferences by lazy {
        SharedPrefsAuthPreferences(appContext)
    }

    override val favoritesPreferences: FavoritesPreferences by lazy {
        SharedPrefsFavoritesPreferences(appContext)
    }

    override val authRepository: AuthRepository by lazy {
        FirebaseAuthRepository(appContext)
    }

    override val communityRepository: CommunityRepository by lazy {
        FirebaseCommunityRepository(
            context = appContext,
            photoCompressor = photoCompressor
        )
    }

    override val promoRepository: PromoRepository by lazy {
        FirebasePromoRepository(appContext)
    }

    override val photoLocationExtractor: PhotoLocationExtractor by lazy {
        ExifPhotoLocationExtractor(appContext)
    }

    override val gpsLocationProvider: GpsLocationProvider by lazy {
        FusedGpsLocationProvider(appContext)
    }

    override val googleSignInHelper: GoogleSignInHelper by lazy {
        GoogleSignInHelper()
    }

    override fun applyColdStartSessionPolicy() {
        if (!authPreferences.isKeepLoggedIn() && FirebaseApp.getApps(appContext).isNotEmpty()) {
            runCatching { Firebase.auth.signOut() }
        }
    }
}
