package com.example.posappv2.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.posappv2.core.Constants
import com.example.posappv2.core.detectCardType
import com.example.posappv2.core.lastFourDigits

class CardEntryViewModel : ViewModel() {

    // ─── Card Input ───────────────────────────────────────────────────────────

    private val _cardNumber = MutableLiveData("")
    val cardNumber: LiveData<String> = _cardNumber

    private val _cardType = MutableLiveData(Constants.CARD_UNKNOWN)
    val cardType: LiveData<String> = _cardType

    private val _cardLastFour = MutableLiveData("")
    val cardLastFour: LiveData<String> = _cardLastFour

    fun setCardNumber(number: String) {
        val digits = number.filter { it.isDigit() }.take(16)
        _cardNumber.value = digits
        _cardType.value = digits.detectCardType()
        _cardLastFour.value = digits.lastFourDigits()
    }

    // ─── Payment Method ───────────────────────────────────────────────────────

    private val _paymentMethod = MutableLiveData(Constants.PAYMENT_CREDIT_DEBIT)
    val paymentMethod: LiveData<String> = _paymentMethod

    fun setPaymentMethod(method: String) { _paymentMethod.value = method }

    // ─── Card Ready State ─────────────────────────────────────────────────────

    /** True once a valid card (≥4 digits) has been entered/simulated */
    private val _isCardReady = MutableLiveData(false)
    val isCardReady: LiveData<Boolean> = _isCardReady

    fun simulateCardRead() {
        // Simulate reading a card – generate a fake card number
        val prefix = when (_paymentMethod.value) {
            Constants.PAYMENT_CONTACTLESS -> "4"
            else -> "4"   // CREDIT/DEBIT — Visa prefix
        }
        val fakeNumber = prefix + (100000000000000L + (Math.random() * 900000000000000L).toLong()).toString().take(15)
        setCardNumber(fakeNumber)
        _isCardReady.value = true
    }

    fun confirmManualEntry() {
        val number = _cardNumber.value ?: ""
        _isCardReady.value = number.length >= 4
    }

    fun reset() {
        _cardNumber.value = ""
        _cardType.value = Constants.CARD_UNKNOWN
        _cardLastFour.value = ""
        _isCardReady.value = false
    }
}
