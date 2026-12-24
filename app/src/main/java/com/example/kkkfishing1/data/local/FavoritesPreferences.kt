package com.example.kkkfishing1.data.local

import android.content.Context

interface FavoritesPreferences {
    fun getFavoriteSpotIds(): Set<String>
    fun toggleFavorite(spotId: String): Set<String>
}

class SharedPrefsFavoritesPreferences(context: Context) : FavoritesPreferences {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun getFavoriteSpotIds(): Set<String> {
        return prefs.getStringSet(KEY_FAVORITE_SPOTS, emptySet())?.toSet().orEmpty()
    }

    override fun toggleFavorite(spotId: String): Set<String> {
        val updated = getFavoriteSpotIds().toMutableSet()
        if (!updated.add(spotId)) {
            updated.remove(spotId)
        }
        prefs.edit().putStringSet(KEY_FAVORITE_SPOTS, updated).apply()
        return updated
    }

    private companion object {
        const val PREFS_NAME = "naksiin_favorites_prefs"
        const val KEY_FAVORITE_SPOTS = "favorite_spot_ids"
    }
}
