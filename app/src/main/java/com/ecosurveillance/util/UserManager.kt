package com.ecosurveillance.util

import android.content.Context
import java.util.UUID

object UserManager {
    private const val PREFS = "eco_prefs"
    private const val KEY_USER_ID = "user_id"

    fun getCurrentUserId(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        var id = prefs.getString(KEY_USER_ID, null)
        if (id == null) {
            id = UUID.randomUUID().toString()
            prefs.edit().putString(KEY_USER_ID, id).apply()
        }
        return id
    }
}


