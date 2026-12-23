package com.example.kkkfishing1.data.local

import android.content.Context

interface AuthPreferences {
    fun isKeepLoggedIn(): Boolean
    fun setKeepLoggedIn(keep: Boolean)
    fun isSaveEmailEnabled(): Boolean
    fun getSavedEmail(): String
    fun saveEmailPreference(enabled: Boolean, email: String)
}

class SharedPrefsAuthPreferences(context: Context) : AuthPreferences {
    private val prefs = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    override fun isKeepLoggedIn(): Boolean {
        return prefs.getBoolean(KEY_KEEP_LOGGED_IN, true)
    }

    override fun setKeepLoggedIn(keep: Boolean) {
        prefs.edit().putBoolean(KEY_KEEP_LOGGED_IN, keep).apply()
    }

    override fun isSaveEmailEnabled(): Boolean {
        return prefs.getBoolean(KEY_SAVE_EMAIL_ENABLED, false)
    }

    override fun getSavedEmail(): String {
        return prefs.getString(KEY_SAVED_EMAIL, "").orEmpty()
    }

    override fun saveEmailPreference(enabled: Boolean, email: String) {
        prefs.edit()
            .putBoolean(KEY_SAVE_EMAIL_ENABLED, enabled)
            .putString(KEY_SAVED_EMAIL, if (enabled) email.trim() else "")
            .apply()
    }

    companion object {
        private const val PREFS_NAME = "fishing_auth_prefs"
        private const val KEY_KEEP_LOGGED_IN = "keep_logged_in"
        private const val KEY_SAVE_EMAIL_ENABLED = "save_email_enabled"
        private const val KEY_SAVED_EMAIL = "saved_email"
    }
}
