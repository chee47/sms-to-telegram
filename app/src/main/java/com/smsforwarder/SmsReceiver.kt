package com.smsforwarder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Принимает системный broadcast SMS_RECEIVED и пересылает сообщение в Telegram,
 * если пользователь включил пересылку и настроил бота.
 *
 * Зарегистрирован в AndroidManifest.xml с защитой android.permission.BROADCAST_SMS —
 * рассылать этот broadcast может только Android-система.
 */
class SmsReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return

        val settings = SettingsManager(context)
        if (!settings.isEnabled || !settings.isConfigured()) return

        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
        if (messages.isNullOrEmpty()) return

        val sender = messages[0].originatingAddress
            ?: context.getString(R.string.unknown_sender)

        // Склеиваем фрагменты длинных SMS
        val body = messages.joinToString("") { it.messageBody }

        val text = context.getString(R.string.telegram_message_template, sender, body)

        // goAsync() даёт BroadcastReceiver дополнительное время на асинхронную работу
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                TelegramSender.sendMessage(settings.botToken, settings.chatId, text)
            } catch (_: Exception) {
                // Ошибку отправки логируем в тишине — UI недоступен внутри Receiver-а
            } finally {
                pendingResult.finish()
            }
        }
    }
}
