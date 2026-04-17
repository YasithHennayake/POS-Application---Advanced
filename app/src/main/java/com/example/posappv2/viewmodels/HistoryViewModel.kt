package com.example.posappv2.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.posappv2.data.database.entities.TransactionEntity
import com.example.posappv2.data.repository.TransactionRepository
import com.example.posappv2.core.Constants
import com.example.posappv2.core.Utils
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch

class HistoryViewModel(
    private val transactionRepository: TransactionRepository
) : ViewModel() {

    private val _activeFilter = MutableStateFlow(Constants.FILTER_ALL)
    val activeFilter: LiveData<String> = _activeFilter.asLiveData()

    @OptIn(ExperimentalCoroutinesApi::class)
    val transactions: LiveData<List<TransactionEntity>> = _activeFilter
        .flatMapLatest { filter ->
            when (filter) {
                Constants.FILTER_APPROVED -> transactionRepository.getTransactionsByStatus(Constants.STATUS_APPROVED)
                Constants.FILTER_DECLINED -> transactionRepository.getTransactionsByStatus(Constants.STATUS_DECLINED)
                Constants.FILTER_TODAY -> {
                    val startOfDay = Utils.startOfTodayMs()
                    transactionRepository.getTransactionsByDateRange(startOfDay, System.currentTimeMillis())
                }
                else -> transactionRepository.allTransactions
            }
        }
        .asLiveData()

    fun setFilter(filter: String) {
        _activeFilter.value = filter
    }

    // ─── Daily Summary ────────────────────────────────────────────────────────

    private val _dailyTotal = MutableLiveData(0.0)
    val dailyTotal: LiveData<Double> = _dailyTotal

    private val _dailyCount = MutableLiveData(0)
    val dailyCount: LiveData<Int> = _dailyCount

    fun loadDailySummary() {
        viewModelScope.launch {
            val startOfDay = Utils.startOfTodayMs()
            _dailyTotal.value = transactionRepository.getDailyTotal(startOfDay)
            _dailyCount.value = transactionRepository.getDailyApprovedCount(startOfDay)
        }
    }
}
