package com.example.posappv2.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class PinEntryViewModel : ViewModel() {

    companion object {
        private const val MAX_PIN_LENGTH = 6
        private const val MIN_PIN_LENGTH = 4
    }

    private val pinBuilder = StringBuilder()

    private val _pinDisplay = MutableLiveData("") // masked display (●●●●)
    val pinDisplay: LiveData<String> = _pinDisplay

    private val _pinLength = MutableLiveData(0)
    val pinLength: LiveData<Int> = _pinLength

    private val _isPinReady = MutableLiveData(false)
    val isPinReady: LiveData<Boolean> = _isPinReady

    fun appendDigit(digit: String) {
        if (pinBuilder.length >= MAX_PIN_LENGTH) return
        pinBuilder.append(digit)
        refresh()
    }

    fun removeLastDigit() {
        if (pinBuilder.isEmpty()) return
        pinBuilder.deleteCharAt(pinBuilder.length - 1)
        refresh()
    }

    fun clearPin() {
        pinBuilder.clear()
        refresh()
    }

    private fun refresh() {
        val len = pinBuilder.length
        _pinLength.value = len
        _pinDisplay.value = "●".repeat(len)
        _isPinReady.value = len >= MIN_PIN_LENGTH
    }

    fun getPin(): String = pinBuilder.toString()

    fun reset() {
        pinBuilder.clear()
        refresh()
    }
}
