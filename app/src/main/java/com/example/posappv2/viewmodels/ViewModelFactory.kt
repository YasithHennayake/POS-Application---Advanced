package com.example.posappv2.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.posappv2.data.repository.SettingsRepository
import com.example.posappv2.data.repository.TransactionRepository

/**
 * Factory that provides repositories to all ViewModels.
 * Register new ViewModels here as the app grows.
 */
class ViewModelFactory(
    private val transactionRepository: TransactionRepository,
    private val settingsRepository: SettingsRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(MainViewModel::class.java) ->
                MainViewModel(transactionRepository, settingsRepository) as T

            modelClass.isAssignableFrom(HistoryViewModel::class.java) ->
                HistoryViewModel(transactionRepository) as T

            modelClass.isAssignableFrom(ProcessingViewModel::class.java) ->
                ProcessingViewModel(transactionRepository, settingsRepository) as T

            modelClass.isAssignableFrom(ReceiptViewModel::class.java) ->
                ReceiptViewModel(transactionRepository) as T

            modelClass.isAssignableFrom(SettingsViewModel::class.java) ->
                SettingsViewModel(settingsRepository, transactionRepository) as T

            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
