package com.orgoneet.app.data.auth

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class SessionState(
    val userId: Long? = null,
    val isDarkMode: Boolean = false
)

class SessionManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("orgoneet_session", Context.MODE_PRIVATE)

    private val _session = MutableStateFlow(
        SessionState(
            userId = prefs.getLong(KEY_USER_ID, -1L).takeIf { it > 0L },
            isDarkMode = prefs.getBoolean(KEY_DARK_MODE, false)
        )
    )
    val session: StateFlow<SessionState> = _session.asStateFlow()

    fun setLoggedInUser(userId: Long) {
        prefs.edit().putLong(KEY_USER_ID, userId).apply()
        _session.value = _session.value.copy(userId = userId)
    }

    fun logout() {
        prefs.edit().remove(KEY_USER_ID).apply()
        _session.value = _session.value.copy(userId = null)
    }

    fun setDarkMode(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DARK_MODE, enabled).apply()
        _session.value = _session.value.copy(isDarkMode = enabled)
    }

    companion object {
        private const val KEY_USER_ID = "logged_in_user_id"
        private const val KEY_DARK_MODE = "dark_mode_enabled"
    }
}
