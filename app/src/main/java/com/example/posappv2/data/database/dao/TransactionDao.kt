package com.example.posappv2.data.database.dao

import androidx.room.*
import com.example.posappv2.data.database.entities.TransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(transaction: TransactionEntity): Long

    @Update
    suspend fun update(transaction: TransactionEntity)

    /** Observe all transactions ordered by newest first */
    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    fun getAllTransactions(): Flow<List<TransactionEntity>>

    /** One-shot fetch for a specific transaction by primary key */
    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun getTransactionById(id: Long): TransactionEntity?

    /** One-shot fetch by unique transaction ID string */
    @Query("SELECT * FROM transactions WHERE transactionId = :transactionId")
    suspend fun getTransactionByTxnId(transactionId: String): TransactionEntity?

    /** Fetch the most recently inserted transaction */
    @Query("SELECT * FROM transactions ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLastTransaction(): TransactionEntity?

    /** Observe transactions filtered by status */
    @Query("SELECT * FROM transactions WHERE status = :status ORDER BY timestamp DESC")
    fun getTransactionsByStatus(status: String): Flow<List<TransactionEntity>>

    /** Observe transactions within a date range (epoch ms) */
    @Query("SELECT * FROM transactions WHERE timestamp BETWEEN :startTime AND :endTime ORDER BY timestamp DESC")
    fun getTransactionsByDateRange(startTime: Long, endTime: Long): Flow<List<TransactionEntity>>

    /** Count of transactions since a given timestamp (for daily summary) */
    @Query("SELECT COUNT(*) FROM transactions WHERE timestamp >= :startOfDay AND status = 'APPROVED'")
    suspend fun getDailyApprovedCount(startOfDay: Long): Int

    /** Sum of approved amounts since a given timestamp */
    @Query("SELECT COALESCE(SUM(amount), 0.0) FROM transactions WHERE status = 'APPROVED' AND transactionType = 'SALE' AND isVoided = 0 AND timestamp >= :startOfDay")
    suspend fun getDailyTotal(startOfDay: Long): Double

    /** Total count of transactions today */
    @Query("SELECT COUNT(*) FROM transactions WHERE timestamp >= :startOfDay")
    suspend fun getDailyTransactionCount(startOfDay: Long): Int
}
