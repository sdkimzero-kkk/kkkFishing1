package com.example.kkkfishing1.platform

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.annotation.StringRes
import com.example.kkkfishing1.R

sealed interface EmergencyActionResult {
    data object Launched : EmergencyActionResult
    data class Failed(
        @StringRes val messageResId: Int,
        val formatArg: String? = null
    ) : EmergencyActionResult
}

object EmergencyActions {
    const val HEAROD_PACKAGE_NAME = "kr.co.avad.marineinfo"
    const val NUMBER_COAST_GUARD = "122"
    const val NUMBER_FIRE_RESCUE = "119"

    fun openHearodOrStore(context: Context): EmergencyActionResult {
        val launchIntent = context.packageManager.getLaunchIntentForPackage(HEAROD_PACKAGE_NAME)
        if (launchIntent != null) {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            return try {
                context.startActivity(launchIntent)
                EmergencyActionResult.Launched
            } catch (_: ActivityNotFoundException) {
                openPlayStore(context)
            }
        }
        return openPlayStore(context)
    }

    fun dialEmergencyNumber(context: Context, number: String): EmergencyActionResult {
        val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(dialIntent)
            EmergencyActionResult.Launched
        } catch (_: ActivityNotFoundException) {
            EmergencyActionResult.Failed(
                messageResId = R.string.sos_fallback_no_telephony,
                formatArg = number
            )
        }
    }

    private fun openPlayStore(context: Context): EmergencyActionResult {
        val marketIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("market://details?id=$HEAROD_PACKAGE_NAME")
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(marketIntent)
            EmergencyActionResult.Launched
        } catch (_: ActivityNotFoundException) {
            val webIntent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://play.google.com/store/apps/details?id=$HEAROD_PACKAGE_NAME")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            try {
                context.startActivity(webIntent)
                EmergencyActionResult.Launched
            } catch (_: ActivityNotFoundException) {
                EmergencyActionResult.Failed(messageResId = R.string.sos_fallback_store_failed)
            }
        }
    }
}
