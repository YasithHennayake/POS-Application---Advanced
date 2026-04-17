package com.example.posappv2.requestmodel

/**
 * Data model representing a request to process a transaction.
 * Used to pass data between screens during the transaction flow.
 */
data class TransactionRequest(
    val amount: Double,
    val transactionType: String,
    val cardNumber: String,      // Full card number (for simulation; not stored)
    val cardLastFour: String,
    val cardType: String,
    val paymentMethod: String,
    val pin: String = "",        // PIN entered by cardholder (not stored in DB)
    val merchantName: String = "",
    val merchantId: String = "",
    val terminalId: String = ""
)
