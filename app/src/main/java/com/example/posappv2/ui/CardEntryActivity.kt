package com.example.posappv2.ui

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.content.Intent
import android.os.Bundle
import android.view.animation.LinearInterpolator
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.posappv2.core.Constants
import com.example.posappv2.core.Utils
import com.example.posappv2.core.gone
import com.example.posappv2.core.toCurrencyString
import com.example.posappv2.core.vibrate
import com.example.posappv2.core.visible
import com.example.posappv2.databinding.ActivityCardEntryBinding
import com.example.posappv2.viewmodels.CardEntryViewModel
import com.google.android.material.tabs.TabLayout

class CardEntryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCardEntryBinding
    private val viewModel: CardEntryViewModel by viewModels()

    private var amount: Double = 0.0
    private var transactionType: String = Constants.TXN_TYPE_SALE
    private var paymentMethod: String = Constants.PAYMENT_CREDIT_DEBIT

    private var cardReadAnimator: ValueAnimator? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCardEntryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        amount = intent.getDoubleExtra(Constants.EXTRA_AMOUNT, 0.0)
        transactionType = intent.getStringExtra(Constants.EXTRA_TRANSACTION_TYPE) ?: Constants.TXN_TYPE_SALE
        paymentMethod = intent.getStringExtra(Constants.EXTRA_PAYMENT_METHOD) ?: Constants.PAYMENT_CREDIT_DEBIT

        viewModel.setPaymentMethod(paymentMethod)

        binding.tvAmountHeader.text = amount.toCurrencyString()
        binding.tvTransactionTypeHeader.text = transactionType

        setupObservers()
        setupTabs()
        setupButtons()
        startCardAnimation()
    }

    override fun onDestroy() {
        super.onDestroy()
        cardReadAnimator?.cancel()
    }

    // ─── Observers ────────────────────────────────────────────────────────────

    private fun setupObservers() {
        viewModel.cardType.observe(this) { cardType ->
            binding.tvCardType.text = if (cardType == Constants.CARD_UNKNOWN) "" else cardType
        }

        viewModel.isCardReady.observe(this) { ready ->
            if (ready) {
                cardReadAnimator?.cancel()
                binding.progressCardRead.gone()
                binding.ivCardReadSuccess.visible()
                binding.tvCardStatus.text = "Card detected! Tap CONTINUE to proceed."
                binding.btnContinue.isEnabled = true
                vibrate(80L)
                Utils.playApprovalTone()
            }
        }
    }

    // ─── Tab Setup (TAP / SWIPE / INSERT) ────────────────────────────────────

    private fun setupTabs() {
        binding.tabLayoutPayment.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                vibrate(30L)
                when (tab.position) {
                    0 -> {
                        viewModel.setPaymentMethod(Constants.PAYMENT_CONTACTLESS)
                        binding.tvCardStatus.text = "Tap your card or device on the reader"
                        binding.ivCardReader.setImageResource(android.R.drawable.ic_menu_upload)
                    }
                    1 -> {
                        viewModel.setPaymentMethod(Constants.PAYMENT_CREDIT_DEBIT)
                        binding.tvCardStatus.text = "Swipe your card through the reader"
                        binding.ivCardReader.setImageResource(android.R.drawable.ic_menu_send)
                    }
                    2 -> {
                        viewModel.setPaymentMethod(Constants.PAYMENT_CREDIT_DEBIT)
                        binding.tvCardStatus.text = "Insert your card into the slot"
                        binding.ivCardReader.setImageResource(android.R.drawable.ic_input_add)
                    }
                }
                resetCardState()
            }
            override fun onTabUnselected(tab: TabLayout.Tab) {}
            override fun onTabReselected(tab: TabLayout.Tab) {}
        })

        // Set default tab based on payment method
        when (paymentMethod) {
            Constants.PAYMENT_CONTACTLESS -> binding.tabLayoutPayment.getTabAt(0)?.select()
            else -> binding.tabLayoutPayment.getTabAt(1)?.select()
        }
    }

    // ─── Buttons ──────────────────────────────────────────────────────────────

    private fun setupButtons() {
        binding.btnCancel.setOnClickListener {
            vibrate(30L)
            finish()
        }

        binding.btnManualEntry.setOnClickListener {
            vibrate(30L)
            showManualEntryDialog()
        }

        binding.btnSimulateRead.setOnClickListener {
            vibrate(50L)
            simulateCardRead()
        }

        binding.btnContinue.setOnClickListener {
            vibrate(50L)
            proceedToPinEntry()
        }
    }

    // ─── Card Animation ───────────────────────────────────────────────────────

    private fun startCardAnimation() {
        cardReadAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 1500L
            repeatMode = ValueAnimator.REVERSE
            repeatCount = ValueAnimator.INFINITE
            interpolator = LinearInterpolator()
            addUpdateListener {
                binding.ivCardReader.alpha = it.animatedValue as Float
            }
            start()
        }
    }

    private fun simulateCardRead() {
        binding.btnSimulateRead.isEnabled = false
        binding.progressCardRead.visible()
        binding.tvCardStatus.text = "Reading card..."

        binding.root.postDelayed({
            viewModel.simulateCardRead()
        }, Constants.CARD_READ_DELAY_MS)
    }

    private fun resetCardState() {
        viewModel.reset()
        binding.btnContinue.isEnabled = false
        binding.ivCardReadSuccess.gone()
        binding.progressCardRead.gone()
        binding.btnSimulateRead.isEnabled = true
    }

    // ─── Manual Entry Dialog ──────────────────────────────────────────────────

    private fun showManualEntryDialog() {
        val input = android.widget.EditText(this).apply {
            hint = "Card Number (16 digits)"
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
            filters = arrayOf(android.text.InputFilter.LengthFilter(19))
        }
        AlertDialog.Builder(this)
            .setTitle("Manual Card Entry")
            .setView(input)
            .setPositiveButton("OK") { _, _ ->
                val number = input.text.toString().filter { it.isDigit() }
                if (number.length >= 4) {
                    viewModel.setCardNumber(number)
                    viewModel.confirmManualEntry()
                } else {
                    vibrate(100L)
                    showToast("Please enter a valid card number")
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showToast(msg: String) {
        android.widget.Toast.makeText(this, msg, android.widget.Toast.LENGTH_SHORT).show()
    }

    // ─── Navigation ───────────────────────────────────────────────────────────

    private fun proceedToPinEntry() {
        val intent = Intent(this, PinEntryActivity::class.java).apply {
            putExtra(Constants.EXTRA_AMOUNT, amount)
            putExtra(Constants.EXTRA_TRANSACTION_TYPE, transactionType)
            putExtra(Constants.EXTRA_CARD_NUMBER, viewModel.cardNumber.value ?: "")
            putExtra(Constants.EXTRA_CARD_LAST_FOUR, viewModel.cardLastFour.value ?: "")
            putExtra(Constants.EXTRA_CARD_TYPE, viewModel.cardType.value ?: Constants.CARD_UNKNOWN)
            putExtra(Constants.EXTRA_PAYMENT_METHOD, viewModel.paymentMethod.value ?: paymentMethod)
        }
        startActivity(intent)
        finish() // Close CardEntryActivity so the back stack is: MainActivity → PinEntry
    }
}
