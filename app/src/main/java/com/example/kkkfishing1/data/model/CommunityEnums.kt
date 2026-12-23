package com.example.kkkfishing1.data.model

import androidx.annotation.StringRes
import com.example.kkkfishing1.R

enum class BoardType(val firestoreValue: String) {
    CHAT("chat"),
    CATCH_PHOTO("catch_photo");

    companion object {
        fun fromFirestore(value: String?): BoardType {
            return entries.firstOrNull { it.firestoreValue == value } ?: CHAT
        }
    }
}

enum class PostCategory(
    val firestoreValue: String,
    @param:StringRes val labelResId: Int,
    val isChatCategory: Boolean
) {
    CATCH_SHARE("catch_share", R.string.category_catch_share, true),
    POINT_SHARE("point_share", R.string.category_point_share, true),
    ECO_CLEANUP("eco_cleanup", R.string.category_eco_cleanup, true),
    FREE_TALK("free_talk", R.string.category_free_talk, true),
    CATCH_PHOTO("catch_photo", R.string.category_catch_photo, false);

    companion object {
        val chatCategories: List<PostCategory> = entries.filter { it.isChatCategory }

        fun fromFirestore(value: String?): PostCategory {
            return entries.firstOrNull { it.firestoreValue == value } ?: FREE_TALK
        }
    }
}

enum class SeaRegion(
    val firestoreValue: String,
    @param:StringRes val labelResId: Int
) {
    EAST("east", R.string.region_east),
    WEST("west", R.string.region_west),
    SOUTH("south", R.string.region_south),
    JEJU("jeju", R.string.region_jeju),
    OTHER("other", R.string.region_other);

    companion object {
        fun fromFirestore(value: String?): SeaRegion? {
            if (value.isNullOrBlank()) return null
            return entries.firstOrNull { it.firestoreValue == value }
        }
    }
}

enum class FishSpecies(
    val firestoreValue: String,
    @param:StringRes val labelResId: Int
) {
    BLACK_PORGY("black_porgy", R.string.species_black_porgy),
    ROCKFISH("rockfish", R.string.species_rockfish),
    FLOUNDER("flounder", R.string.species_flounder),
    MACKEREL("mackerel", R.string.species_mackerel),
    JACOPEVER("jacopever", R.string.species_jacopever),
    SEA_BASS("sea_bass", R.string.species_sea_bass),
    WEBFOOT_OCTOPUS("webfoot_octopus", R.string.species_webfoot_octopus),
    CUTTLEFISH("cuttlefish", R.string.species_cuttlefish),
    OTHER("other", R.string.species_other);

    companion object {
        fun fromFirestore(value: String?): FishSpecies? {
            return entries.firstOrNull { it.firestoreValue == value }
        }
    }
}
