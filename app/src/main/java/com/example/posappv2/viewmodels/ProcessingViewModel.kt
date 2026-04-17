package com.example.posappv2.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.posappv2.data.database.entities.TransactionEntity
import com.example.posappv2.data.repository.SettingsRepository
import com.example.posappv2.data.repository.TransactionRepository
import com.example.posappv2.requestmodel.TransactionRequest
import com.example.posappv2.responsemodel.TransactionResponse
import com.example.posappv2.core.Constants
import com.example.posappv2.core.Utils
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class ProcessingState { PROCESSING, APPROVED, DECLINED, ERROR }

class ProcessingViewModel(
    private val transactionRepository: TransactionRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _state = MutableLiveData(ProcessingState.PROCESSING)
    val state: LiveData<ProcessingState> = _state

    private val _response = MutableLiveData<TransactionResponse?>()
    val response: LiveData<TransactionResponse?> = _response

    private val _savedTransactionId = MutableLiveData<Long>(-1L)
    val savedTransactionId: LiveData<Long> = _savedTransactionId

    private val _statusMessage = MutableLiveData("Processing...")
    val statusMessage: LiveData<String> = _statusMessage

    /**
     * Run the full transaction simulation:
     * 1. Simulate network delay
     * 2. Determine approval/decline
     * 3. Persist to Room database
     */
    fun processTransaction(request: TransactionRequest) {
        viewModelScope.launch {
            _state.value = ProcessingState.PROCESSING
            _statusMessage.value = "Connecting to bank..."

            // Simulate processing delay
            delay(Constants.PROCESSING_DELAY_MS)
            _statusMessage.value = "Authorising..."
            delay(500L)

            // Get merchant settings for the DB record
            val settings = settingsRepository.getSettings()

            // Simulate the transaction
            val response = Utils.simulateTransaction(request)
            _response.value = response

            // Persist to database
            val entity = TransactionEntity(
                transactionId = response.transactionId,
                amount = response.amount,
                cardLastFour = response.cardLastFour,
                cardType = response.cardType,
                transactionType = request.transactionType,
                paymentMethod = request.paymentMethod,
                status = response.status,
                timestamp = response.timestamp,
                merchantName = settings?.merchantName ?: Constants.DEFAULT_MERCHANT_NAME,
                merchantId = settings?.merchantId ?: Constants.DEFAULT_MERCHANT_ID,
                terminalId = settings?.terminalId ?: Constants.DEFAULT_TERMINAL_ID
            )
            val insertedId = transactionRepository.insert(entity)
            _savedTransactionId.value = insertedId

            // Update UI state
            _state.value = if (response.status == Constants.STATUS_APPROVED)
                ProcessingState.APPROVED else ProcessingState.DECLINED
            _statusMessage.value = response.responseMessage
        }
    }
}
