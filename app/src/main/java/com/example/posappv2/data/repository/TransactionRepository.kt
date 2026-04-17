package com.example.posappv2.data.repository

import com.example.posappv2.data.database.dao.TransactionDao
import com.example.posappv2.data.database.entities.TransactionEntity
import kotlinx.coroutines.flow.Flow

/**
 * Single source of truth for transaction data.
 * Abstracts the Room DAO from ViewModels.
 */
class TransactionRepository(private val transactionDao: TransactionDao) {

    val allTransactions: Flow<List<TransactionEntity>> = transactionDao.getAllTransactions()

    suspend fun insert(transaction: TransactionEntity): Long =
        transactionDao.insert(transaction)

    suspend fun update(transaction: TransactionEntity) =
        transactionDao.update(transaction)

    suspend fun getTransactionById(id: Long): TransactionEntity? =
        transactionDao.getTransactionById(id)

    suspend fun getTransactionByTxnId(transactionId: String): TransactionEntity? =
        transactionDao.getTransactionByTxnId(transactionId)

    suspend fun getLastTransaction(): TransactionEntity? =
        transactionDao.getLastTransaction()

    fun getTransactionsByStatus(status: String): Flow<List<TransactionEntity>> =
        transactionDao.getTransactionsByStatus(status)

    fun getTransactionsByDateRange(startTime: Long, endTime: Long): Flow<List<TransactionEntity>> =
        transactionDao.getTransactionsByDateRange(startTime, endTime)

    suspend fun getDailyApprovedCount(startOfDay: Long): Int =
        transactionDao.getDailyApprovedCount(startOfDay)

    suspend fun getDailyTotal(startOfDay: Long): Double =
        transactionDao.getDailyTotal(startOfDay)

    suspend fun getDailyTransactionCount(startOfDay: Long): Int =
        transactionDao.getDailyTransactionCount(startOfDay)
}
