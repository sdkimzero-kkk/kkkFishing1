package com.example.kkkfishing1.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val FishingLightColorScheme = lightColorScheme(
    primary = SeaNavy,
    onPrimary = SurfaceWhite,
    primaryContainer = SeaNavyLight,
    onPrimaryContainer = SeaNavyDark,
    secondary = DeepTeal,
    onSecondary = SurfaceWhite,
    secondaryContainer = SoftMint,
    onSecondaryContainer = SeaNavyDark,
    error = SosRed,
    onError = SurfaceWhite,
    background = WarmCream,
    onBackground = InkPrimary,
    surface = SurfaceWhite,
    onSurface = InkPrimary,
    surfaceVariant = WarmCream,
    onSurfaceVariant = InkSecondary,
    outline = DividerSand
)

@Composable
fun KkkFishing1Theme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = FishingLightColorScheme,
        typography = Typography,
        content = content
    )
}
