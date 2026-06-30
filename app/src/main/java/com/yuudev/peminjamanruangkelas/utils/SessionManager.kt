package com.yuudev.peminjamanruangkelas.utils

import android.content.Context

class SessionManager(
    context: Context
) {

    private val prefs =
        context.getSharedPreferences(
            "admin_session",
            Context.MODE_PRIVATE
        )

    fun saveLogin() {

        prefs.edit()
            .putBoolean(
                "is_login",
                true
            )
            .apply()

    }

    fun isLogin(): Boolean {

        return prefs.getBoolean(
            "is_login",
            false
        )

    }

    fun logout() {

        prefs.edit()
            .clear()
            .apply()

    }

}