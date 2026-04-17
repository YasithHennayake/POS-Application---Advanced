package com.example.posappv2.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.posappv2.core.Constants
import com.example.posappv2.core.Utils
import com.example.posappv2.core.toCurrencyString
import com.example.posappv2.core.vibrate
import com.example.posappv2.databinding.ActivityPinEntryBinding
import com.example.posappv2.viewmodels.PinEntryViewModel

class PinEntryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPinEntryBinding
    private val viewModel: PinEntryViewModel by viewModels()

    private var amount: Double = 0.0
    private var transactionType: String = Constants.TXN_TYPE_SALE
    private var cardNumber: String = ""
    private var cardLastFour: String = ""
    private var cardType: String = Constants.CARD_UNKNOWN
    private var paymentMethod: String = Constants.PAYMENT_CREDIT_DEBIT

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPinEntryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Receive data from CardEntryActivity
        amount = intent.getDoubleExtra(Constants.EXTRA_AMOUNT, 0.0)
        transactionType = intent.getStringExtra(Constants.EXTRA_TRANSACTION_TYPE) ?: Constants.TXN_TYPE_SALE
        cardNumber = intent.getStringExtra(Constants.EXTRA_CARD_NUMBER) ?: ""
        cardLastFour = intent.getStringExtra(Constants.EXTRA_CARD_LAST_FOUR) ?: ""
        cardType = intent.getStringExtra(Constants.EXTRA_CARD_TYPE) ?: Constants.CARD_UNKNOWN
        paymentMethod = intent.getStringExtra(Constants.EXTRA_PAYMENT_METHOD) ?: Constants.PAYMENT_CREDIT_DEBIT

        // Display card info
        binding.tvCardInfo.text = "$cardType  ****$cardLastFour"
        binding.tvAmountPin.text = amount.toCurrencyString()
        binding.tvPaymentMethod.text = paymentMethod

        setupObservers()
        setupPinPad()
    }

    // ─── Observers ────────────────────────────────────────────────────────────

    private fun setupObservers() {
        viewModel.pinDisplay.observe(this) { display ->
            binding.tvPinDisplay.text = display.ifEmpty { "Enter PIN" }
        }

        viewModel.isPinReady.observe(this) { ready ->
            binding.btnConfirmPin.isEnabled = ready
        }
    }

    // ─── PIN Pad Setup ────────────────────────────────────────────────────────

    private fun setupPinPad() {
        val digitMap = mapOf(
            binding.pinBtn1 to "1", binding.pinBtn2 to "2", binding.pinBtn3 to "3",
            binding.pinBtn4 to "4", binding.pinBtn5 to "5", binding.pinBtn6 to "6",
            binding.pinBtn7 to "7", binding.pinBtn8 to "8", binding.pinBtn9 to "9",
            binding.pinBtn0 to "0"
        )

        digitMap.forEach { (button, digit) ->
            button.setOnClickListener {
                vibrate(25L)
                Utils.playKeyTone()
                viewModel.appendDigit(digit)
            }
        }

        binding.pinBtnClear.setOnClickListener {
            vibrate(40L)
            viewModel.clearPin()
        }

        binding.pinBtnBackspace.setOnClickListener {
            vibrate(30L)
            viewModel.removeLastDigit()
        }

        binding.btnCancelPin.setOnClickListener {
            vibrate(50L)
            finish()
        }

        binding.btnConfirmPin.setOnClickListener {
            vibrate(60L)
            proceedToProcessing()
        }
    }

    // ─── Navigation ───────────────────────────────────────────────────────────

    private fun proceedToProcessing() {
        val intent = Intent(this, ProcessingActivity::class.java).apply {
            putExtra(Constants.EXTRA_AMOUNT, amount)
            putExtra(Constants.EXTRA_TRANSACTION_TYPE, transactionType)
            putExtra(Constants.EXTRA_CARD_NUMBER, cardNumber)
            putExtra(Constants.EXTRA_CARD_LAST_FOUR, cardLastFour)
            putExtra(Constants.EXTRA_CARD_TYPE, cardType)
            putExtra(Constants.EXTRA_PAYMENT_METHOD, paymentMethod)
            putExtra(Constants.EXTRA_PIN, viewModel.getPin())
        }
        startActivity(intent)
        // Close PIN screen so user can't go back to it after processing
        finish()
    }
}
