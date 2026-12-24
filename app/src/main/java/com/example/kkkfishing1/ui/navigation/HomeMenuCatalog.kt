package com.example.kkkfishing1.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Air
import androidx.compose.material.icons.outlined.Anchor
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.DirectionsBoat
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.HealthAndSafety
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Phishing
import androidx.compose.material.icons.outlined.PlayCircleOutline
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material.icons.outlined.Water
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.outlined.Waves
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.kkkfishing1.R

enum class MenuCategory {
    QUICK_BAR,
    FISHING_GRID
}

enum class HomeMenuId(val routeArg: String) {
    WINDY("windy"),
    MARINE_WEATHER("marine_weather"),
    TIDE_INFO("tide_info"),
    FISHING_POINTS("fishing_points"),
    SEA_CCTV("sea_cctv"),
    WEATHER_TIDE("weather_tide"),
    CHAT_ROOM("chat_room"),
    CATCH_PHOTOS("catch_photos"),
    BREAKWATER_INFO("breakwater_info"),
    BOAT_FISHING("boat_fishing"),
    PAID_FISHING("paid_fishing"),
    YOUTUBE_PROMO("youtube_promo"),
    ECO_CLEANUP("eco_cleanup"),
    MY_LOG("my_log"),
    FISHING_SAFETY("fishing_safety")
}

data class HomeMenuItem(
    val id: HomeMenuId,
    @StringRes val titleResId: Int,
    val icon: ImageVector,
    val category: MenuCategory,
    val isImplemented: Boolean = false
)

object HomeMenuCatalog {
    val quickBarItems: List<HomeMenuItem> = listOf(
        HomeMenuItem(
            id = HomeMenuId.WINDY,
            titleResId = R.string.quick_windy,
            icon = Icons.Outlined.Air,
            category = MenuCategory.QUICK_BAR,
            isImplemented = true
        ),
        HomeMenuItem(
            id = HomeMenuId.MARINE_WEATHER,
            titleResId = R.string.quick_marine_weather,
            icon = Icons.Outlined.WbSunny,
            category = MenuCategory.QUICK_BAR,
            isImplemented = true
        ),
        HomeMenuItem(
            id = HomeMenuId.TIDE_INFO,
            titleResId = R.string.quick_tide_info,
            icon = Icons.Outlined.Waves,
            category = MenuCategory.QUICK_BAR,
            isImplemented = true
        )
    )

    val fishingGridItems: List<HomeMenuItem> = listOf(
        HomeMenuItem(
            id = HomeMenuId.FISHING_POINTS,
            titleResId = R.string.menu_fishing_points,
            icon = Icons.Outlined.LocationOn,
            category = MenuCategory.FISHING_GRID,
            isImplemented = true
        ),
        HomeMenuItem(
            id = HomeMenuId.SEA_CCTV,
            titleResId = R.string.menu_sea_cctv,
            icon = Icons.Outlined.Videocam,
            category = MenuCategory.FISHING_GRID,
            isImplemented = true
        ),
        HomeMenuItem(
            id = HomeMenuId.WEATHER_TIDE,
            titleResId = R.string.menu_weather_tide,
            icon = Icons.Outlined.Water,
            category = MenuCategory.FISHING_GRID,
            isImplemented = true
        ),
        HomeMenuItem(
            id = HomeMenuId.CHAT_ROOM,
            titleResId = R.string.menu_chat_room,
            icon = Icons.Outlined.ChatBubbleOutline,
            category = MenuCategory.FISHING_GRID,
            isImplemented = true
        ),
        HomeMenuItem(
            id = HomeMenuId.CATCH_PHOTOS,
            titleResId = R.string.menu_catch_photos,
            icon = Icons.Outlined.PhotoLibrary,
            category = MenuCategory.FISHING_GRID,
            isImplemented = true
        ),
        HomeMenuItem(
            id = HomeMenuId.BREAKWATER_INFO,
            titleResId = R.string.menu_breakwater_info,
            icon = Icons.Outlined.Anchor,
            category = MenuCategory.FISHING_GRID,
            isImplemented = true
        ),
        HomeMenuItem(
            id = HomeMenuId.BOAT_FISHING,
            titleResId = R.string.menu_boat_fishing,
            icon = Icons.Outlined.DirectionsBoat,
            category = MenuCategory.FISHING_GRID,
            isImplemented = true
        ),
        HomeMenuItem(
            id = HomeMenuId.PAID_FISHING,
            titleResId = R.string.menu_paid_fishing,
            icon = Icons.Outlined.Phishing,
            category = MenuCategory.FISHING_GRID,
            isImplemented = true
        ),
        HomeMenuItem(
            id = HomeMenuId.YOUTUBE_PROMO,
            titleResId = R.string.menu_youtube_promo,
            icon = Icons.Outlined.PlayCircleOutline,
            category = MenuCategory.FISHING_GRID,
            isImplemented = true
        ),
        HomeMenuItem(
            id = HomeMenuId.ECO_CLEANUP,
            titleResId = R.string.menu_eco_cleanup,
            icon = Icons.Outlined.Eco,
            category = MenuCategory.FISHING_GRID,
            isImplemented = true
        ),
        HomeMenuItem(
            id = HomeMenuId.MY_LOG,
            titleResId = R.string.menu_my_log,
            icon = Icons.Outlined.Book,
            category = MenuCategory.FISHING_GRID,
            isImplemented = true
        ),
        HomeMenuItem(
            id = HomeMenuId.FISHING_SAFETY,
            titleResId = R.string.menu_fishing_safety,
            icon = Icons.Outlined.HealthAndSafety,
            category = MenuCategory.FISHING_GRID,
            isImplemented = true
        )
    )

    val allItems: List<HomeMenuItem> = quickBarItems + fishingGridItems

    @StringRes
    fun resolveTitleResId(menuIdArg: String?): Int {
        return allItems.firstOrNull { it.id.routeArg == menuIdArg }?.titleResId
            ?: R.string.coming_soon_title_default
    }
}
