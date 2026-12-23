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
    const val POST_DETAIL_PATTERN = "post/detail/{postId}"
    const val POST_COMPOSE_PATTERN = "post/compose/{boardType}?category={category}"
    const val COMING_SOON_PATTERN = "coming_soon/{menuId}"

    fun postDetail(postId: String): String = "post/detail/$postId"
    fun postCompose(boardType: String, category: String = ""): String =
        "post/compose/$boardType?category=$category"
    fun comingSoon(menuId: String): String = "coming_soon/$menuId"
}
