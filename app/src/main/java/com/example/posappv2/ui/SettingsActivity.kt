package com.example.posappv2.ui

import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.posappv2.core.Constants
import com.example.posappv2.core.gone
import com.example.posappv2.core.toCurrencyString
import com.example.posappv2.core.vibrate
import com.example.posappv2.core.visible
import com.example.posappv2.data.database.AppDatabase
import com.example.posappv2.data.repository.SettingsRepository
import com.example.posappv2.data.repository.TransactionRepository
import com.example.posappv2.databinding.ActivitySettingsBinding
import com.example.posappv2.viewmodels.SettingsViewModel
import com.example.posappv2.viewmodels.ViewModelFactory

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding

    private val viewModel: SettingsViewModel by viewModels {
        val db = AppDatabase.getInstance(applicationContext)
        ViewModelFactory(
            TransactionRepository(db.transactionDao()),
            SettingsRepository(db.settingsDao())
        )
    }

    private var isAuthenticated = false
    private val pinBuilder = StringBuilder()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        showPinScreen()
        setupPinPad()
        setupSettingsForm()
        setupObservers()
    }

    // ─── PIN Guard ────────────────────────────────────────────────────────────

    private fun showPinScreen() {
        binding.layoutPinGuard.visible()
        binding.layoutSettingsContent.gone()
    }

    private fun showSettingsScreen() {
        isAuthenticated = true
        binding.layoutPinGuard.gone()
        binding.layoutSettingsContent.visible()
        viewModel.loadSettings()
    }

    private fun setupPinPad() {
        val digitMap = mapOf(
            binding.settingsPinBtn1 to "1", binding.settingsPinBtn2 to "2",
            binding.settingsPinBtn3 to "3", binding.settingsPinBtn4 to "4",
            binding.settingsPinBtn5 to "5", binding.settingsPinBtn6 to "6",
            binding.settingsPinBtn7 to "7", binding.settingsPinBtn8 to "8",
            binding.settingsPinBtn9 to "9", binding.settingsPinBtn0 to "0"
        )

        digitMap.forEach { (button, digit) ->
            button.setOnClickListener {
                vibrate(25L)
                if (pinBuilder.length < 6) {
                    pinBuilder.append(digit)
                    updatePinDisplay()
                }
                if (pinBuilder.length >= 4) {
                    // Auto-validate once 4 digits entered
                    viewModel.validatePin(pinBuilder.toString())
                }
            }
        }

        binding.settingsPinBtnClear.setOnClickListener {
            vibrate(30L)
            pinBuilder.clear()
            updatePinDisplay()
            binding.tvPinError.gone()
        }

        binding.settingsPinBtnBackspace.setOnClickListener {
            vibrate(25L)
            if (pinBuilder.isNotEmpty()) {
                pinBuilder.deleteCharAt(pinBuilder.length - 1)
                updatePinDisplay()
            }
        }

        binding.btnCancelSettings.setOnClickListener {
            vibrate(30L)
            finish()
        }
    }

    private fun updatePinDisplay() {
        binding.tvSettingsPinDisplay.text = "●".repeat(pinBuilder.length)
    }

    // ─── Settings Form ────────────────────────────────────────────────────────

    private fun setupSettingsForm() {
        binding.btnSaveSettings.setOnClickListener {
            vibrate(40L)
            val merchantName = binding.etMerchantName.text.toString().trim()
            val merchantId = binding.etMerchantId.text.toString().trim()
            val terminalId = binding.etTerminalId.text.toString().trim()
            val newPin = binding.etNewPin.text.toString().trim()
            viewModel.saveSettings(merchantName, merchantId, terminalId, newPin)
        }

        binding.btnCancelSettingsForm.setOnClickListener {
            vibrate(30L)
            finish()
        }
    }

    // ─── Observers ────────────────────────────────────────────────────────────

    private fun setupObservers() {
        viewModel.pinValid.observe(this) { valid ->
            if (valid) {
                viewModel.resetPinFlag()
                showSettingsScreen()
            } else if (pinBuilder.length >= 4) {
                vibrate(150L)
                binding.tvPinError.visible()
                binding.tvPinError.text = "Incorrect PIN. Try again."
                pinBuilder.clear()
                updatePinDisplay()
            }
        }

        viewModel.settings.observe(this) { settings ->
            settings?.let {
                binding.etMerchantName.setText(it.merchantName)
                binding.etMerchantId.setText(it.merchantId)
                binding.etTerminalId.setText(it.terminalId)
                binding.tvCurrentMerchant.text = it.merchantName
                binding.tvCurrentMerchantId.text = "ID: ${it.merchantId}"
                binding.tvCurrentTerminalId.text = "Terminal: ${it.terminalId}"
            }
        }

        viewModel.saveSuccess.observe(this) { success ->
            if (success) {
                viewModel.resetSaveFlag()
                vibrate(80L)
                android.widget.Toast.makeText(this, "Settings saved successfully", android.widget.Toast.LENGTH_SHORT).show()
            }
        }

        viewModel.dailyCount.observe(this) { count ->
            binding.tvSettingsDailyCount.text = "Transactions today: $count"
        }

        viewModel.dailyTotal.observe(this) { total ->
            binding.tvSettingsDailyTotal.text = "Daily total: ${total.toCurrencyString()}"
        }
    }
}
