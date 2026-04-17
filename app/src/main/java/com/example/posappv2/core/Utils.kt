package com.example.posappv2.core

import android.media.AudioManager
import android.media.ToneGenerator
import com.example.posappv2.core.Constants.AUTO_APPROVE_THRESHOLD
import com.example.posappv2.core.Constants.AUTO_DECLINE_THRESHOLD
import com.example.posappv2.core.Constants.RESP_APPROVED
import com.example.posappv2.core.Constants.RESP_DECLINED
import com.example.posappv2.core.Constants.RESP_INSUFFICIENT_FUNDS
import com.example.posappv2.core.Constants.STATUS_APPROVED
import com.example.posappv2.core.Constants.STATUS_DECLINED
import com.example.posappv2.requestmodel.TransactionRequest
import com.example.posappv2.responsemodel.TransactionResponse
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

object Utils {

    /**
     * Generate a unique transaction ID.
     * Format: TXN + yyyyMMddHHmmss + 3-digit random suffix
     */
    fun generateTransactionId(): String {
        val dateStr = SimpleDateFormat("yyyyMMddHHmmss", Locale.US).format(Date())
        val suffix = Random.nextInt(100, 999)
        return "TXN$dateStr$suffix"
    }

    /**
     * Generate a random 6-character authorization code for approved transactions.
     */
    fun generateAuthCode(): String {
        val chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"
        return (1..6).map { chars[Random.nextInt(chars.length)] }.joinToString("")
    }

    /**
     * Simulate transaction approval/decline logic:
     * - Amount < $100  → Always APPROVED
     * - Amount > $1000 → Always DECLINED
     * - $100–$1000     → 80% approved, 20% declined
     */
    fun simulateTransaction(request: TransactionRequest): TransactionResponse {
        val now = System.currentTimeMillis()
        val txnId = generateTransactionId()

        val isApproved = when {
            request.amount <= 0.0 -> false
            request.amount < AUTO_APPROVE_THRESHOLD -> true
            request.amount > AUTO_DECLINE_THRESHOLD -> false
            else -> Random.nextFloat() < 0.80f  // 80% approval rate
        }

        return if (isApproved) {
            TransactionResponse(
                transactionId = txnId,
                status = STATUS_APPROVED,
                responseCode = RESP_APPROVED,
                responseMessage = "APPROVED",
                amount = request.amount,
                cardLastFour = request.cardLastFour,
                cardType = request.cardType,
                timestamp = now,
                authorizationCode = generateAuthCode()
            )
        } else {
            val respCode = if (request.amount > AUTO_DECLINE_THRESHOLD) RESP_INSUFFICIENT_FUNDS else RESP_DECLINED
            TransactionResponse(
                transactionId = txnId,
                status = STATUS_DECLINED,
                responseCode = respCode,
                responseMessage = "DECLINED",
                amount = request.amount,
                cardLastFour = request.cardLastFour,
                cardType = request.cardType,
                timestamp = now,
                authorizationCode = ""
            )
        }
    }

    /**
     * Return the start of today in epoch milliseconds.
     */
    fun startOfTodayMs(): Long {
        val cal = java.util.Calendar.getInstance()
        cal.set(java.util.Calendar.HOUR_OF_DAY, 0)
        cal.set(java.util.Calendar.MINUTE, 0)
        cal.set(java.util.Calendar.SECOND, 0)
        cal.set(java.util.Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    /**
     * Play a short approval beep (success tone).
     */
    fun playApprovalTone() {
        try {
            val toneGen = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 80)
            toneGen.startTone(ToneGenerator.TONE_PROP_ACK, 300)
        } catch (e: Exception) { /* Ignore if audio not available */ }
    }

    /**
     * Play a short decline beep (error tone).
     */
    fun playDeclineTone() {
        try {
            val toneGen = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 80)
            toneGen.startTone(ToneGenerator.TONE_PROP_NACK, 500)
        } catch (e: Exception) { /* Ignore if audio not available */ }
    }

    /**
     * Play a short key-press click tone.
     */
    fun playKeyTone() {
        try {
            val toneGen = ToneGenerator(AudioManager.STREAM_DTMF, 40)
            toneGen.startTone(ToneGenerator.TONE_DTMF_0, 80)
        } catch (e: Exception) { /* Ignore */ }
    }
}
