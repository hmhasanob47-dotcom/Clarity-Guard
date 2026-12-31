package com.example.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.security.MessageDigest

data class GuardPreferencesState(
    val blockedSitesCount: Int = 2070,
    val lastUpdatedMillis: Long = System.currentTimeMillis(),
    val isPinEnabled: Boolean = false,
    val isPremiumUnlocked: Boolean = false,
    val isProtectionLive: Boolean = true,
)

class AppPreferences(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(
        "clarity_guard_prefs",
        Context.MODE_PRIVATE,
    )

    private val _state = MutableStateFlow(loadState())
    val state: StateFlow<GuardPreferencesState> = _state.asStateFlow()

    private fun loadState(): GuardPreferencesState = GuardPreferencesState(
        blockedSitesCount = prefs.getInt(KEY_BLOCKED_SITES_COUNT, 2070),
        lastUpdatedMillis = prefs.getLong(KEY_LAST_UPDATED, System.currentTimeMillis()),
        isPinEnabled = prefs.getString(KEY_PIN_HASH, null) != null,
        isPremiumUnlocked = prefs.getBoolean(KEY_PREMIUM_UNLOCKED, false),
        isProtectionLive = prefs.getBoolean(KEY_PROTECTION_LIVE, true),
    )

    fun refreshBlocklist(): Int {
        val current = prefs.getInt(KEY_BLOCKED_SITES_COUNT, 2070)
        val updated = current + 14
        val now = System.currentTimeMillis()
        prefs.edit()
            .putInt(KEY_BLOCKED_SITES_COUNT, updated)
            .putLong(KEY_LAST_UPDATED, now)
            .putBoolean(KEY_PROTECTION_LIVE, true)
            .apply()
        _state.value = loadState()
        return updated
    }

    fun setPin(rawPin: String) {
        val hash = sha256(rawPin)
        prefs.edit().putString(KEY_PIN_HASH, hash).apply()
        _state.value = loadState()
    }

    fun clearPin() {
        prefs.edit().remove(KEY_PIN_HASH).apply()
        _state.value = loadState()
    }

    fun verifyPin(rawPin: String): Boolean {
        val stored = prefs.getString(KEY_PIN_HASH, null) ?: return true
        return stored == sha256(rawPin)
    }

    fun setPremiumUnlocked(unlocked: Boolean) {
        prefs.edit().putBoolean(KEY_PREMIUM_UNLOCKED, unlocked).apply()
        _state.value = loadState()
    }

    fun setProtectionLive(live: Boolean) {
        prefs.edit().putBoolean(KEY_PROTECTION_LIVE, live).apply()
        _state.value = loadState()
    }

    private fun sha256(value: String): String {
        val salt = "clarity_guard_v1:"
        val digest = MessageDigest.getInstance("SHA-256")
            .digest((salt + value).toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    companion object {
        private const val KEY_BLOCKED_SITES_COUNT = "blocked_sites_count"
        private const val KEY_LAST_UPDATED = "last_updated_millis"
        private const val KEY_PIN_HASH = "pin_hash"
        private const val KEY_PREMIUM_UNLOCKED = "premium_unlocked"
        private const val KEY_PROTECTION_LIVE = "protection_live"
    }
}
