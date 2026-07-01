package com.caterlink.app.data.local.session

import android.content.Context

/**
 * Penyimpanan sesi login sederhana memakai SharedPreferences (sesuai rancangan PDF).
 */
class SessionManager(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    var idUser: Long
        get() = prefs.getLong(KEY_ID_USER, -1L)
        set(value) = prefs.edit().putLong(KEY_ID_USER, value).apply()

    val isLoggedIn: Boolean
        get() = idUser > 0L

    fun login(idUser: Long) {
        prefs.edit().putLong(KEY_ID_USER, idUser).apply()
    }

    fun logout() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val PREF_NAME = "caterlink_session"
        private const val KEY_ID_USER = "id_user"
    }
}
