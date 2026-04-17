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

class MainViewModel(
    private val transactionRepository: TransactionRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    // ─── Amount Entry State ───────────────────────────────────────────────────

    private val _displayAmount = MutableLiveData("0.00")
    val displayAmount: LiveData<String> = _displayAmount

    private var rawInput = StringBuilder()
    private var hasDecimal = false

    fun appendDigit(digit: String) {
        // Prevent leading zeros (e.g., "007")
        if (rawInput.isEmpty() && digit == "0") return
        // Max 8 digits before decimal, max 2 after
        if (hasDecimal) {
            val decimalPart = rawInput.toString().substringAfterLast(".")
            if (decimalPart.length >= 2) return
        } else {
            val intPart = rawInput.toString()
            if (intPart.length >= 6) return
        }
        rawInput.append(digit)
        updateDisplay()
    }

    fun appendDecimal() {
        if (hasDecimal) return
        if (rawInput.isEmpty()) rawInput.append("0")
        rawInput.append(".")
        hasDecimal = true
        updateDisplay()
    }

    fun clearLastDigit() {
        if (rawInput.isEmpty()) return
        val last = rawInput.last()
        if (last == '.') hasDecimal = false
        rawInput.deleteCharAt(rawInput.length - 1)
        updateDisplay()
    }

    fun clearAll() {
        rawInput.clear()
        hasDecimal = false
        _displayAmount.value = "0.00"
    }

    private fun updateDisplay() {
        val input = rawInput.toString()
        _displayAmount.value = when {
            input.isEmpty() -> "0.00"
            input.endsWith(".") -> "${input}00"
            hasDecimal -> {
                val parts = input.split(".")
                val dec = parts[1].padEnd(2, '0').take(2)
                "${parts[0]}.$dec"
            }
            else -> "$input.00"
        }
    }

    fun getAmount(): Double = _displayAmount.value?.toDoubleOrNull() ?: 0.0

    // ─── Transaction Type ─────────────────────────────────────────────────────

    private val _selectedTransactionType = MutableLiveData(Constants.TXN_TYPE_SALE)
    val selectedTransactionType: LiveData<String> = _selectedTransactionType

    fun setTransactionType(type: String) { _selectedTransactionType.value = type }

    // ─── Payment Method ───────────────────────────────────────────────────────

    private val _selectedPaymentMethod = MutableLiveData(Constants.PAYMENT_CREDIT_DEBIT)
    val selectedPaymentMethod: LiveData<String> = _selectedPaymentMethod

    fun setPaymentMethod(method: String) { _selectedPaymentMethod.value = method }

    // ─── Settings ─────────────────────────────────────────────────────────────

    private val _settings = MutableLiveData<SettingsEntity>()
    val settings: LiveData<SettingsEntity> = _settings

    init {
        loadSettings()
    }

    private fun loadSettings() {
        viewModelScope.launch {
            val s = settingsRepository.getSettings()
            _settings.value = s ?: SettingsEntity()
        }
    }

    fun refreshSettings() = loadSettings()

    // ─── Daily Summary ────────────────────────────────────────────────────────

    private val _dailyCount = MutableLiveData(0)
    val dailyCount: LiveData<Int> = _dailyCount

    private val _dailyTotal = MutableLiveData(0.0)
    val dailyTotal: LiveData<Double> = _dailyTotal

    fun loadDailySummary() {
        viewModelScope.launch {
            val startOfDay = Utils.startOfTodayMs()
            _dailyCount.value = transactionRepository.getDailyTransactionCount(startOfDay)
            _dailyTotal.value = transactionRepository.getDailyTotal(startOfDay)
        }
    }
}
