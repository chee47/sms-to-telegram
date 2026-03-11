package com.smsforwarder

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.smsforwarder.databinding.ActivityMainBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var settings: SettingsManager

    // Разрешения, которые нужны приложению
    private val requiredPermissions: Array<String> by lazy {
        buildList {
            add(Manifest.permission.RECEIVE_SMS)
            add(Manifest.permission.READ_SMS)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }.toTypedArray()
    }

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val smsGranted = permissions[Manifest.permission.RECEIVE_SMS] == true
        if (smsGranted) {
            Toast.makeText(this, R.string.permissions_granted, Toast.LENGTH_SHORT).show()
        } else {
            // Без SMS-разрешения включить пересылку нельзя
            binding.switchEnabled.isChecked = false
            settings.isEnabled = false
            Toast.makeText(this, R.string.sms_permission_required, Toast.LENGTH_LONG).show()
        }
        updateStatus()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)

        settings = SettingsManager(this)

        setupUI()
        loadSettings()
        updateStatus()
    }

    private fun setupUI() {
        // Переключатель включения/выключения пересылки
        binding.switchEnabled.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                if (!hasSmsPermission()) {
                    // Запросим разрешение; переключатель вернётся назад если откажут
                    requestAppPermissions()
                    return@setOnCheckedChangeListener
                }
                if (!settings.isConfigured()) {
                    binding.switchEnabled.isChecked = false
                    Toast.makeText(this, R.string.configure_settings_first, Toast.LENGTH_LONG).show()
                    return@setOnCheckedChangeListener
                }
            }
            settings.isEnabled = isChecked
            updateStatus()
        }

        binding.btnSaveSettings.setOnClickListener { saveSettings() }
        binding.btnTestConnection.setOnClickListener { testConnection() }
        binding.btnRequestPermission.setOnClickListener { requestAppPermissions() }
    }

    private fun loadSettings() {
        binding.etBotToken.setText(settings.botToken)
        binding.etChatId.setText(settings.chatId)
        // Включаем переключатель только если есть и настройки, и разрешение
        binding.switchEnabled.isChecked = settings.isEnabled && hasSmsPermission()
    }

    private fun saveSettings() {
        val token = binding.etBotToken.text.toString().trim()
        val chatId = binding.etChatId.text.toString().trim()

        if (token.isBlank() || chatId.isBlank()) {
            Toast.makeText(this, R.string.fill_all_fields, Toast.LENGTH_SHORT).show()
            return
        }

        settings.botToken = token
        settings.chatId = chatId
        Toast.makeText(this, R.string.settings_saved, Toast.LENGTH_SHORT).show()
        updateStatus()
    }

    private fun testConnection() {
        val token = binding.etBotToken.text.toString().trim()
        val chatId = binding.etChatId.text.toString().trim()

        if (token.isBlank() || chatId.isBlank()) {
            Toast.makeText(this, R.string.fill_all_fields, Toast.LENGTH_SHORT).show()
            return
        }

        binding.btnTestConnection.isEnabled = false
        binding.tvStatus.text = getString(R.string.testing_connection)

        lifecycleScope.launch {
            val success = withContext(Dispatchers.IO) {
                try {
                    TelegramSender.sendMessage(token, chatId, getString(R.string.test_message_text))
                    true
                } catch (e: Exception) {
                    false
                }
            }

            binding.btnTestConnection.isEnabled = true
            if (success) {
                Toast.makeText(this@MainActivity, R.string.test_success, Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this@MainActivity, R.string.test_failed, Toast.LENGTH_LONG).show()
            }
            updateStatus()
        }
    }

    private fun updateStatus() {
        val smsGranted = hasSmsPermission()
        val configured = settings.isConfigured()
        val enabled = settings.isEnabled && smsGranted && configured

        // Текст статуса
        binding.tvStatus.text = when {
            !smsGranted -> getString(R.string.status_no_permission)
            !configured -> getString(R.string.status_not_configured)
            enabled     -> getString(R.string.status_active)
            else        -> getString(R.string.status_disabled)
        }

        // Индикатор-точка
        val activeColor   = ContextCompat.getColor(this, R.color.status_active)
        val inactiveColor = ContextCompat.getColor(this, R.color.status_inactive)
        binding.tvStatusIndicator.setTextColor(if (enabled) activeColor else inactiveColor)
        binding.tvStatusIndicator.text = if (enabled) "●" else "○"

        // Кнопка запроса разрешений
        binding.btnRequestPermission.visibility =
            if (!smsGranted) android.view.View.VISIBLE else android.view.View.GONE
    }

    private fun hasSmsPermission(): Boolean =
        ContextCompat.checkSelfPermission(this, Manifest.permission.RECEIVE_SMS) ==
                PackageManager.PERMISSION_GRANTED

    private fun requestAppPermissions() {
        permissionLauncher.launch(requiredPermissions)
    }
}
