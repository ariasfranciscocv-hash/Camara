package com.example.utils

import android.content.Context
import android.content.SharedPreferences

object PrefsManager {
    private const val PREF_NAME = "teclado_prefs"
    private const val KEY_IS_REGISTERED = "is_registered_camera"
    private const val KEY_MAIN_ID = "main_id"
    private const val KEY_VERIFIER = "verifier_code"

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    fun isCameraRegistered(context: Context): Boolean {
        return getPrefs(context).getBoolean(KEY_IS_REGISTERED, false)
    }

    fun saveCameraRegistration(context: Context, mainId: String, verifier: String) {
        getPrefs(context).edit()
            .putBoolean(KEY_IS_REGISTERED, true)
            .putString(KEY_MAIN_ID, mainId)
            .putString(KEY_VERIFIER, verifier)
            .apply()
    }

    fun getMainId(context: Context): String {
        return getPrefs(context).getString(KEY_MAIN_ID, "") ?: ""
    }

    fun getVerifier(context: Context): String {
        return getPrefs(context).getString(KEY_VERIFIER, "") ?: ""
    }
}
