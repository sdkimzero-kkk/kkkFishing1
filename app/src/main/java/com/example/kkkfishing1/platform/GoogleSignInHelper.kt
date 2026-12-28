package com.example.kkkfishing1.platform

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.util.Log
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException

sealed interface GoogleSignInResult {
    data class Success(val idToken: String) : GoogleSignInResult
    data object Cancelled : GoogleSignInResult
    data object MissingWebClientId : GoogleSignInResult
    data object NoCredential : GoogleSignInResult
    data class Failed(val cause: Throwable? = null) : GoogleSignInResult
}

class GoogleSignInHelper {

    suspend fun requestGoogleIdToken(activityContext: Context): GoogleSignInResult {
        val webClientId = resolveWebClientId(activityContext)
        if (webClientId.isNullOrBlank()) {
            Log.e(TAG, "Missing default_web_client_id")
            return GoogleSignInResult.MissingWebClientId
        }

        // Use explicit Sign-in with Google button flow to avoid One Tap cooldown / false NoCredentialException
        val signInWithGoogleOption = GetSignInWithGoogleOption.Builder(webClientId)
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(signInWithGoogleOption)
            .build()

        val activity = activityContext.findActivity() ?: activityContext
        val credentialManager = CredentialManager.create(activity)

        return try {
            val response = credentialManager.getCredential(
                context = activity,
                request = request
            )
            val credential = response.credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                GoogleSignInResult.Success(idToken = googleTokenCredential.idToken)
            } else {
                Log.e(TAG, "Unexpected credential type: ${credential::class.simpleName}")
                GoogleSignInResult.Failed()
            }
        } catch (_: GetCredentialCancellationException) {
            GoogleSignInResult.Cancelled
        } catch (e: NoCredentialException) {
            Log.e(TAG, "NoCredentialException: ${e.type} - ${e.message}", e)
            GoogleSignInResult.NoCredential
        } catch (e: GoogleIdTokenParsingException) {
            Log.e(TAG, "GoogleIdTokenParsingException: ${e.message}", e)
            GoogleSignInResult.Failed(e)
        } catch (e: GetCredentialException) {
            Log.e(TAG, "GetCredentialException: ${e.type} - ${e.message}", e)
            GoogleSignInResult.Failed(e)
        } catch (e: Exception) {
            Log.e(TAG, "Unexpected sign-in error: ${e.message}", e)
            GoogleSignInResult.Failed(e)
        }
    }

    @Suppress("DEPRECATION")
    fun createLegacySignInIntent(context: Context): Intent? {
        val webClientId = resolveWebClientId(context) ?: return null
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(webClientId)
            .requestEmail()
            .build()
        val activity = context.findActivity() ?: context
        return GoogleSignIn.getClient(activity, gso).signInIntent
    }

    @Suppress("DEPRECATION")
    fun parseLegacySignInResult(data: Intent?): GoogleSignInResult {
        return try {
            val account = GoogleSignIn.getSignedInAccountFromIntent(data).getResult(ApiException::class.java)
            val idToken = account?.idToken
            if (!idToken.isNullOrBlank()) {
                GoogleSignInResult.Success(idToken)
            } else {
                GoogleSignInResult.Failed(IllegalStateException("Missing idToken from legacy GoogleSignIn"))
            }
        } catch (e: ApiException) {
            Log.e(TAG, "Legacy GoogleSignIn ApiException status=${e.statusCode}: ${e.message}", e)
            when (e.statusCode) {
                12501 -> GoogleSignInResult.Cancelled
                else -> GoogleSignInResult.Failed(e)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Legacy GoogleSignIn failed: ${e.message}", e)
            GoogleSignInResult.Failed(e)
        }
    }

    private fun resolveWebClientId(context: Context): String? {
        val resId = context.resources.getIdentifier(
            "default_web_client_id",
            "string",
            context.packageName
        )
        if (resId == 0) return null
        return runCatching { context.getString(resId) }.getOrNull()
    }

    private fun Context.findActivity(): Activity? {
        var ctx: Context? = this
        while (ctx is ContextWrapper) {
            if (ctx is Activity) return ctx
            ctx = ctx.baseContext
        }
        return null
    }

    private companion object {
        const val TAG = "GoogleSignIn"
    }
}
