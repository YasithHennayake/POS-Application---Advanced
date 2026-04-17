package com.example.posappv2.core

object Constants {

    // ─── Intent Extra Keys ───────────────────────────────────────────────────
    const val EXTRA_AMOUNT = "extra_amount"
    const val EXTRA_TRANSACTION_TYPE = "extra_transaction_type"
    const val EXTRA_CARD_NUMBER = "extra_card_number"
    const val EXTRA_CARD_LAST_FOUR = "extra_card_last_four"
    const val EXTRA_CARD_TYPE = "extra_card_type"
    const val EXTRA_PAYMENT_METHOD = "extra_payment_method"
    const val EXTRA_PIN = "extra_pin"
    const val EXTRA_TRANSACTION_ID = "extra_transaction_id"
    const val EXTRA_DB_ID = "extra_db_id"

    // ─── Transaction Types ────────────────────────────────────────────────────
    const val TXN_TYPE_SALE = "SALE"
    const val TXN_TYPE_REFUND = "REFUND"
    const val TXN_TYPE_BALANCE = "BALANCE_INQUIRY"

    // ─── Payment Methods ──────────────────────────────────────────────────────
    const val PAYMENT_CREDIT_DEBIT = "CREDIT/DEBIT"
    const val PAYMENT_CONTACTLESS = "CONTACTLESS"

    // ─── Card Types ───────────────────────────────────────────────────────────
    const val CARD_VISA = "VISA"
    const val CARD_MASTERCARD = "MASTERCARD"
    const val CARD_AMEX = "AMEX"
    const val CARD_DISCOVER = "DISCOVER"
    const val CARD_UNKNOWN = "UNKNOWN"

    // ─── Transaction Status ───────────────────────────────────────────────────
    const val STATUS_APPROVED = "APPROVED"
    const val STATUS_DECLINED = "DECLINED"
    const val STATUS_VOIDED = "VOIDED"

    // ─── Response Codes ───────────────────────────────────────────────────────
    const val RESP_APPROVED = "00"
    const val RESP_DECLINED = "05"
    const val RESP_INSUFFICIENT_FUNDS = "51"
    const val RESP_INVALID_CARD = "14"

    // ─── Simulation Thresholds ────────────────────────────────────────────────
    /** Amounts below this are always approved */
    const val AUTO_APPROVE_THRESHOLD = 100.0
    /** Amounts above this are always declined */
    const val AUTO_DECLINE_THRESHOLD = 1000.0

    // ─── Processing Delays (ms) ──────────────────────────────────────────────
    const val CARD_READ_DELAY_MS = 1500L
    const val PROCESSING_DELAY_MS = 2500L
    const val RESULT_DISPLAY_DELAY_MS = 1000L

    // ─── Default Merchant Info ────────────────────────────────────────────────
    const val DEFAULT_MERCHANT_NAME = "Novus Store"
    const val DEFAULT_MERCHANT_ID = "M123456"
    const val DEFAULT_TERMINAL_ID = "T001"
    const val DEFAULT_SETTINGS_PIN = "1234"

    // ─── Filter Types ─────────────────────────────────────────────────────────
    const val FILTER_ALL = "ALL"
    const val FILTER_TODAY = "TODAY"
    const val FILTER_APPROVED = "APPROVED"
    const val FILTER_DECLINED = "DECLINED"
}
