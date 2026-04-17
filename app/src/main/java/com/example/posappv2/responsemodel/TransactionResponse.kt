package com.example.posappv2.responsemodel

/**
 * Data model representing the result of a processed transaction.
 */
data class TransactionResponse(
    val transactionId: String,
    val status: String,               // APPROVED, DECLINED
    val responseCode: String,         // "00" = approved, "05" = declined, etc.
    val responseMessage: String,      // Human-readable response message
    val amount: Double,
    val cardLastFour: String,
    val cardType: String,
    val timestamp: Long,
    val authorizationCode: String = ""
)
