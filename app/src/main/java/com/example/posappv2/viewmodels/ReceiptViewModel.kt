package com.example.posappv2.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.posappv2.data.database.entities.TransactionEntity
import com.example.posappv2.data.repository.TransactionRepository
import com.example.posappv2.core.Constants
import kotlinx.coroutines.launch

class ReceiptViewModel(
    private val transactionRepository: TransactionRepository
) : ViewModel() {

    private val _transaction = MutableLiveData<TransactionEntity?>()
    val transaction: LiveData<TransactionEntity?> = _transaction

    private val _voidSuccess = MutableLiveData(false)
    val voidSuccess: LiveData<Boolean> = _voidSuccess

    fun loadTransaction(dbId: Long) {
        viewModelScope.launch {
            _transaction.value = transactionRepository.getTransactionById(dbId)
        }
    }

    fun loadTransactionByTxnId(transactionId: String) {
        viewModelScope.launch {
            _transaction.value = transactionRepository.getTransactionByTxnId(transactionId)
        }
    }

    /**
     * Void the current transaction (mark as VOIDED).
     */
    fun voidTransaction() {
        viewModelScope.launch {
            val txn = _transaction.value ?: return@launch
            if (txn.status == Constants.STATUS_APPROVED && !txn.isVoided) {
                val voided = txn.copy(isVoided = true, status = Constants.STATUS_VOIDED)
                transactionRepository.update(voided)
                _transaction.value = voided
                _voidSuccess.value = true
            }
        }
    }
}
