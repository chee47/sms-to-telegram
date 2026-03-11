package com.smsforwarder

import android.content.Context
import android.content.SharedPreferences

/**
 * Хранит настройки приложения в SharedPreferences.
 * Доступ к токену и Chat ID — только локально на устройстве.
 */
class SettingsManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var botToken: String
        get() = prefs.getString(KEY_BOT_TOKEN, "") ?: ""
        set(value) = prefs.edit().putString(KEY_BOT_TOKEN, value.trim()).apply()

    var chatId: String
        get() = prefs.getString(KEY_CHAT_ID, "") ?: ""
        set(value) = prefs.edit().putString(KEY_CHAT_ID, value.trim()).apply()

    var isEnabled: Boolean
        get() = prefs.getBoolean(KEY_ENABLED, false)
        set(value) = prefs.edit().putBoolean(KEY_ENABLED, value).apply()

    fun isConfigured(): Boolean = botToken.isNotBlank() && chatId.isNotBlank()

    companion object {
        private const val PREFS_NAME = "sms_forwarder_prefs"
        private const val KEY_BOT_TOKEN = "bot_token"
        private const val KEY_CHAT_ID = "chat_id"
        private const val KEY_ENABLED = "is_enabled"
    }
}
