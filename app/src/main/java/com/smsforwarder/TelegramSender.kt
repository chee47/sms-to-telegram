package com.smsforwarder

import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * Отправляет текстовые сообщения через Telegram Bot API.
 * Все вызовы должны выполняться в фоновом потоке (IO dispatcher).
 */
object TelegramSender {

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    /**
     * Отправляет [text] в чат [chatId] через бота с токеном [botToken].
     * Поддерживает HTML-разметку (parse_mode=HTML).
     * @throws IOException при сетевой ошибке или неверном ответе Telegram
     */
    @Throws(IOException::class)
    fun sendMessage(botToken: String, chatId: String, text: String) {
        require(botToken.isNotBlank()) { "Bot token must not be empty" }
        require(chatId.isNotBlank()) { "Chat ID must not be empty" }
        require(text.isNotBlank()) { "Message text must not be empty" }

        val url = "https://api.telegram.org/bot${botToken}/sendMessage"

        val body = FormBody.Builder()
            .add("chat_id", chatId)
            .add("text", text)
            .add("parse_mode", "HTML")
            .build()

        val request = Request.Builder()
            .url(url)
            .post(body)
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                val errorBody = response.body?.string() ?: "no body"
                throw IOException("Telegram API error ${response.code}: $errorBody")
            }
        }
    }
}
