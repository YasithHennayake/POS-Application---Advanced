package com.example.posappv2.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity representing a POS transaction stored in the local database.
 */
@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    /** Unique transaction identifier (e.g. TXN20241217001) */
    val transactionId: String,

    /** Transaction amount in dollars */
    val amount: Double,

    /** Last 4 digits of the card */
    val cardLastFour: String,

    /** Card type: VISA, MASTERCARD, AMEX, DISCOVER, UNKNOWN */
    val cardType: String,

    /** Transaction type: SALE, REFUND, BALANCE_INQUIRY */
    val transactionType: String,

    /** Payment method: CREDIT, DEBIT, CONTACTLESS */
    val paymentMethod: String,

    /** Transaction status: APPROVED, DECLINED, VOIDED */
    val status: String,

    /** Unix epoch timestamp in milliseconds */
    val timestamp: Long,

    /** Merchant name at time of transaction */
    val merchantName: String,

    /** Merchant ID at time of transaction */
    val merchantId: String,

    /** Terminal ID at time of transaction */
    val terminalId: String,

    /** Whether this transaction has been voided */
    val isVoided: Boolean = false
)
