package com.example.kkkfishing1.ui.splash

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kkkfishing1.R
import com.example.kkkfishing1.domain.SplashStage

private val SplashBrandLight = Color(0xFF285363)
private val SplashBackgroundLight = Color(0xFFF6F4EE)
private val SplashBrandDark = Color(0xFFFFFFFF)
private val SplashBackgroundDark = Color(0xFF102433)

// Matches Android 12+ system SplashScreen animated icon box (288dp x 288dp, full-window centered).
private val SystemSplashIconSize = 288.dp

@Composable
fun NaksiinSplashOverlay(
    stage: SplashStage,
    onRetryClick: () -> Unit,
    modifier: Modifier = Modifier,
    darkTheme: Boolean = isSystemInDarkTheme()
) {
    val brandColor = if (darkTheme) SplashBrandDark else SplashBrandLight
    val bgColor = if (darkTheme) SplashBackgroundDark else SplashBackgroundLight
    val splashIconResId = if (darkTheme) {
        R.drawable.ic_splash_ci_dark
    } else {
        R.drawable.ic_splash_ci_light
    }

    val messageResId = when (stage) {
        SplashStage.INITIAL -> R.string.splash_loading_initial
        SplashStage.SLOW_CHECKING -> R.string.splash_loading_slow
        SplashStage.TIMED_OUT_RETRY -> R.string.splash_loading_timeout
        SplashStage.FINISHED -> R.string.splash_loading_initial
    }

    AnimatedVisibility(
        visible = stage != SplashStage.FINISHED,
        exit = fadeOut(animationSpec = tween(durationMillis = 350)),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(bgColor)
                .testTag("naksiin_splash_overlay")
        ) {
            // 1:1 exact match with Stage 1 system SplashScreen icon
            Image(
                painter = painterResource(id = splashIconResId),
                contentDescription = stringResource(id = R.string.home_brand_title),
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(SystemSplashIconSize)
                    .align(Alignment.Center)
            )

            Text(
                text = stringResource(id = messageResId),
                color = brandColor,
                fontSize = 17.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = 64.dp)
                    .padding(horizontal = 24.dp)
            )

            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 96.dp, start = 24.dp, end = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                LinearProgressIndicator(
                    modifier = Modifier
                        .width(210.dp)
                        .height(3.dp),
                    color = brandColor,
                    trackColor = brandColor.copy(alpha = 0.16f),
                    strokeCap = StrokeCap.Round
                )

                if (stage == SplashStage.TIMED_OUT_RETRY) {
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedButton(
                        onClick = onRetryClick,
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.dp, brandColor.copy(alpha = 0.6f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = brandColor),
                        modifier = Modifier.testTag("splash_retry_button")
                    ) {
                        Text(text = stringResource(id = R.string.splash_retry_button))
                    }
                }
            }
        }
    }
}
