package com.example.posappv2.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.posappv2.data.database.entities.SettingsEntity
import com.example.posappv2.data.repository.SettingsRepository
import com.example.posappv2.data.repository.TransactionRepository
import com.example.posappv2.core.Constants
import com.example.posappv2.core.Utils
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val transactionRepository: TransactionRepository
) : ViewModel() {

    private val _settings = MutableLiveData<SettingsEntity>()
    val settings: LiveData<SettingsEntity> = _settings

    private val _saveSuccess = MutableLiveData(false)
    val saveSuccess: LiveData<Boolean> = _saveSuccess

    private val _pinValid = MutableLiveData(false)
    val pinValid: LiveData<Boolean> = _pinValid

    // ─── Daily Summary ────────────────────────────────────────────────────────

    private val _dailyCount = MutableLiveData(0)
    val dailyCount: LiveData<Int> = _dailyCount

    private val _dailyTotal = MutableLiveData(0.0)
    val dailyTotal: LiveData<Double> = _dailyTotal

    init {
        loadSettings()
        loadDailySummary()
    }

    fun loadSettings() {
        viewModelScope.launch {
            _settings.value = settingsRepository.getSettings() ?: SettingsEntity()
        }
    }

    /**
     * Validate the entered PIN against the stored settings PIN.
     */
    fun validatePin(enteredPin: String) {
        viewModelScope.launch {
            val storedPin = settingsRepository.getSettings()?.settingsPin
                ?: Constants.DEFAULT_SETTINGS_PIN
            _pinValid.value = (enteredPin == storedPin)
        }
    }

    fun saveSettings(
        merchantName: String,
        merchantId: String,
        terminalId: String,
        newPin: String
    ) {
        viewModelScope.launch {
            val current = settingsRepository.getSettings() ?: SettingsEntity()
            val updated = current.copy(
                merchantName = merchantName.ifBlank { current.merchantName },
                merchantId = merchantId.ifBlank { current.merchantId },
                terminalId = terminalId.ifBlank { current.terminalId },
                settingsPin = newPin.ifBlank { current.settingsPin }
            )
            settingsRepository.saveSettings(updated)
            _settings.value = updated
            _saveSuccess.value = true
        }
    }

    private fun loadDailySummary() {
        viewModelScope.launch {
            val startOfDay = Utils.startOfTodayMs()
            _dailyCount.value = transactionRepository.getDailyTransactionCount(startOfDay)
            _dailyTotal.value = transactionRepository.getDailyTotal(startOfDay)
        }
    }

    fun resetSaveFlag() { _saveSuccess.value = false }
    fun resetPinFlag() { _pinValid.value = false }
}
