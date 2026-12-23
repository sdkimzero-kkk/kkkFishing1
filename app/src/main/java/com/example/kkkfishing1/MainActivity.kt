package com.example.kkkfishing1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.example.kkkfishing1.ui.FishingApp
import com.example.kkkfishing1.ui.theme.KkkFishing1Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        var isEssentialBootstrapReady = false
        splashScreen.setKeepOnScreenCondition { !isEssentialBootstrapReady }
        splashScreen.setOnExitAnimationListener { splashViewProvider ->
            splashViewProvider.remove()
        }

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val appContainer = (application as FishingApplication).container
        isEssentialBootstrapReady = true

        setContent {
            KkkFishing1Theme {
                FishingApp(appContainer = appContainer)
            }
        }
    }
}
