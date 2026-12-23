package com.example.kkkfishing1

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test

class HomeAndSosUiTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    private fun waitForSplashToFinish() {
        composeRule.waitUntil(timeoutMillis = 6_000L) {
            composeRule.onAllNodesWithTag("naksiin_splash_overlay").fetchSemanticsNodes().isEmpty()
        }
    }

    @Test
    fun splashTransitionsToHomeWithFreePromoBannerAndSosButton() {
        waitForSplashToFinish()
        val context = composeRule.activity
        composeRule.onNodeWithTag("top_free_promo_banner").assertIsDisplayed()
        composeRule.onAllNodesWithText(context.getString(R.string.home_free_promo_banner))
            .onFirst()
            .assertIsDisplayed()
        composeRule.onNodeWithTag("sos_button").assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.menu_fishing_points))
            .assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.menu_breakwater_info))
            .assertIsDisplayed()
    }

    @Test
    fun threeConsecutiveSosTapsOpenAndCancelEmergencyDialog() {
        waitForSplashToFinish()
        val context = composeRule.activity
        val sosButton = composeRule.onNodeWithTag("sos_button")

        sosButton.performClick()
        sosButton.performClick()
        composeRule.onNodeWithTag("sos_guide_dialog").assertDoesNotExist()

        sosButton.performClick()
        composeRule.onNodeWithTag("sos_guide_dialog").assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.sos_dialog_title))
            .assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.sos_action_open_hearod))
            .assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.sos_action_call_122))
            .assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.sos_action_call_119))
            .assertIsDisplayed()

        composeRule.onNodeWithTag("sos_cancel_button").performClick()
        composeRule.onNodeWithTag("sos_guide_dialog").assertDoesNotExist()
    }

    @Test
    fun navigatingToProfileTabShowsGuestLoginOptions() {
        waitForSplashToFinish()
        val context = composeRule.activity
        composeRule.onNodeWithText(context.getString(R.string.tab_profile)).performClick()
        composeRule.onNodeWithTag("profile_screen").assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.profile_login_button))
            .assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.profile_google_button))
            .assertIsDisplayed()
    }
}
