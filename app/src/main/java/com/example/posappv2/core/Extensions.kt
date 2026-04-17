package com.example.posappv2.core

import android.app.Activity
import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.HapticFeedbackConstants
import android.view.View
import android.widget.Toast
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ─── View Extensions ─────────────────────────────────────────────────────────

fun View.visible() { visibility = View.VISIBLE }
fun View.gone() { visibility = View.GONE }
fun View.invisible() { visibility = View.INVISIBLE }

fun View.hapticClick() {
    performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
}

// ─── Context Extensions ───────────────────────────────────────────────────────

fun Context.showToast(message: String, duration: Int = Toast.LENGTH_SHORT) {
    Toast.makeText(this, message, duration).show()
}

fun Context.vibrate(durationMs: Long = 50L) {
    try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            manager.defaultVibrator.vibrate(
                VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE)
            )
        } else {
            @Suppress("DEPRECATION")
            val vibrator = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(
                    VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE)
                )
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(durationMs)
            }
        }
    } catch (e: Exception) {
        // Vibration not available – ignore silently
    }
}

// ─── Double / Currency Extensions ────────────────────────────────────────────

fun Double.toCurrencyString(): String {
    return NumberFormat.getCurrencyInstance(Locale.US).format(this)
}

fun Double.toAmountString(): String = String.format(Locale.US, "%.2f", this)

// ─── Long / Date Extensions ───────────────────────────────────────────────────

fun Long.toDateTimeString(): String {
    val sdf = SimpleDateFormat("MM/dd/yyyy HH:mm:ss", Locale.US)
    return sdf.format(Date(this))
}

fun Long.toDateString(): String {
    val sdf = SimpleDateFormat("MM/dd/yyyy", Locale.US)
    return sdf.format(Date(this))
}

fun Long.toTimeString(): String {
    val sdf = SimpleDateFormat("HH:mm:ss", Locale.US)
    return sdf.format(Date(this))
}

// ─── String / Card Extensions ────────────────────────────────────────────────

/** Detect card type from the first digit of the card number */
fun String.detectCardType(): String {
    return when {
        this.startsWith("4") -> "VISA"
        this.startsWith("5") -> "MASTERCARD"
        this.startsWith("3") -> "AMEX"
        this.startsWith("6") -> "DISCOVER"
        else -> "UNKNOWN"
    }
}

/** Return last 4 digits of a card number string */
fun String.lastFourDigits(): String = if (length >= 4) takeLast(4) else this

/** Mask card number for display: **** **** **** 1234 */
fun String.maskCardNumber(): String {
    val digits = filter { it.isDigit() }
    val lastFour = digits.takeLast(4)
    return "**** **** **** $lastFour"
}

/** Format card number with spaces every 4 digits */
fun String.formatCardNumber(): String {
    val digits = filter { it.isDigit() }.take(16)
    return digits.chunked(4).joinToString(" ")
}
