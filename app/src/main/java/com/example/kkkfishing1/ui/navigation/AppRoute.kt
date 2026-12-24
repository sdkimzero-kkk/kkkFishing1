package com.example.kkkfishing1.ui.navigation

import androidx.annotation.StringRes
import com.example.kkkfishing1.R

enum class BottomTab(
    val route: String,
    @StringRes val labelResId: Int
) {
    HOME(AppRoute.HOME, R.string.tab_home),
    MAP(AppRoute.MAP, R.string.tab_map),
    CHAT(AppRoute.CHAT, R.string.tab_chat),
    FAVORITES(AppRoute.FAVORITES, R.string.tab_favorites),
    PROFILE(AppRoute.PROFILE, R.string.tab_profile)
}

object AppRoute {
    const val HOME = "home"
    const val MAP = "map"
    const val CHAT = "chat"
    const val FAVORITES = "favorites"
    const val PROFILE = "profile"
    const val LOGIN = "auth/login"
    const val SIGN_UP = "auth/signup"
    const val CATCH_PHOTOS = "catch_photos"
    const val MY_LOG = "my_log"
    const val FISHING_POINTS = "spots/fishing_points"
    const val BREAKWATER_INFO = "spots/breakwater_info"
    const val BOAT_FISHING = "spots/boat_fishing"
    const val SPOT_DETAIL_PATTERN = "spots/detail/{spotId}"
    const val PAID_FISHING = "paid_fishing"
    const val YOUTUBE_PROMO = "youtube_promo"
    const val WINDY_WEATHER = "marine/windy"
    const val WEATHER_TIDE = "marine/weather_tide"
    const val SEA_CCTV = "marine/sea_cctv"
    const val FISHING_SAFETY = "marine/safety"
    const val MARINE_WEB_PATTERN = "marine/web?title={title}&url={url}"
    const val POST_DETAIL_PATTERN = "post/detail/{postId}"
    const val POST_COMPOSE_PATTERN = "post/compose/{boardType}?category={category}"
    const val COMING_SOON_PATTERN = "coming_soon/{menuId}"

    fun marineWeb(title: String, url: String): String =
        "marine/web?title=${java.net.URLEncoder.encode(title, "UTF-8")}&url=${java.net.URLEncoder.encode(url, "UTF-8")}"

    fun spotDetail(spotId: String): String = "spots/detail/$spotId"
    fun postDetail(postId: String): String = "post/detail/$postId"
    fun postCompose(boardType: String, category: String = ""): String =
        "post/compose/$boardType?category=$category"
    fun comingSoon(menuId: String): String = "coming_soon/$menuId"
}
