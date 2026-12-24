package com.example.kkkfishing1.data.model

import androidx.annotation.StringRes
import com.example.kkkfishing1.R

enum class CookingPolicy(
    val key: String,
    @StringRes val labelResId: Int
) {
    ALLOWED("allowed", R.string.spot_cooking_allowed),
    DESIGNATED_ONLY("designated_only", R.string.spot_cooking_designated),
    PROHIBITED("prohibited", R.string.spot_cooking_prohibited)
}

enum class RestroomGrade(
    val key: String,
    @StringRes val labelResId: Int,
    @StringRes val descResId: Int
) {
    A("A", R.string.restroom_grade_a, R.string.restroom_grade_a_desc),
    B("B", R.string.restroom_grade_b, R.string.restroom_grade_b_desc),
    C("C", R.string.restroom_grade_c, R.string.restroom_grade_c_desc),
    D("D", R.string.restroom_grade_d, R.string.restroom_grade_d_desc),
    NONE("none", R.string.restroom_grade_none, R.string.restroom_grade_none_desc)
}

enum class SpotType(
    val key: String,
    @StringRes val labelResId: Int
) {
    BREAKWATER("breakwater", R.string.spot_type_breakwater),
    NATIONAL_PARK("national_park", R.string.spot_type_national_park),
    FISHING_POINT("fishing_point", R.string.spot_type_fishing_point),
    BOAT_PORT("boat_port", R.string.spot_type_boat_port)
}

data class NearbyRestroom(
    val id: String,
    val name: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val distanceMeters: Int,
    val openTime: String = "",
    val hasCctv: Boolean = false,
    val hasBell: Boolean = false,
    val hasDiaper: Boolean = false
)

data class FishingSpot(
    val id: String,
    val name: String,
    val spotType: SpotType,
    val seaRegion: SeaRegion,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val isNationalPark: Boolean = false,
    val cookingPolicy: CookingPolicy,
    val restroomGrade: RestroomGrade,
    val fishSpecies: List<FishSpecies>,
    val note: String = "",
    val phone: String = "",
    val fee: String = "",
    val publicType: String = "",
    val rawFishText: String = "",
    val nearbyRestrooms: List<NearbyRestroom> = emptyList()
)

data class PaidCatchReport(
    val reportId: String,
    val authorUid: String,
    val authorNickname: String,
    val parkName: String,
    val seaRegion: SeaRegion,
    val fishSpecies: List<FishSpecies>,
    val summary: String,
    val contactInfo: String = "",
    val createdAtEpochMs: Long = 0L
)

data class YoutubePromo(
    val promoId: String,
    val authorUid: String,
    val authorNickname: String,
    val youtubeUrl: String,
    val videoId: String,
    val thumbnailUrl: String,
    val createdAtEpochMs: Long = 0L
)
