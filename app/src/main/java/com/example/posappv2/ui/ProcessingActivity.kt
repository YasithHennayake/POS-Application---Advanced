package com.example.posappv2.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.posappv2.core.Constants
import com.example.posappv2.core.Utils
import com.example.posappv2.R
import com.example.posappv2.core.gone
import com.example.posappv2.core.toCurrencyString
import com.example.posappv2.core.vibrate
import com.example.posappv2.core.visible
import com.example.posappv2.data.database.AppDatabase
import com.example.posappv2.data.repository.SettingsRepository
import com.example.posappv2.data.repository.TransactionRepository
import com.example.posappv2.databinding.ActivityProcessingBinding
import com.example.posappv2.requestmodel.TransactionRequest
import com.example.posappv2.viewmodels.ProcessingState
import com.example.posappv2.viewmodels.ProcessingViewModel
import com.example.posappv2.viewmodels.ViewModelFactory

class ProcessingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProcessingBinding

    private val viewModel: ProcessingViewModel by viewModels {
        val db = AppDatabase.getInstance(applicationContext)
        ViewModelFactory(
            TransactionRepository(db.transactionDao()),
            SettingsRepository(db.settingsDao())
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProcessingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Prevent going back during processing
        onBackPressedDispatcher.addCallback(this,
            object : androidx.activity.OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    // Block back press during processing
                }
            }
        )

        val amount = intent.getDoubleExtra(Constants.EXTRA_AMOUNT, 0.0)
        val transactionType = intent.getStringExtra(Constants.EXTRA_TRANSACTION_TYPE) ?: Constants.TXN_TYPE_SALE
        val cardNumber = intent.getStringExtra(Constants.EXTRA_CARD_NUMBER) ?: ""
        val cardLastFour = intent.getStringExtra(Constants.EXTRA_CARD_LAST_FOUR) ?: ""
        val cardType = intent.getStringExtra(Constants.EXTRA_CARD_TYPE) ?: Constants.CARD_UNKNOWN
        val paymentMethod = intent.getStringExtra(Constants.EXTRA_PAYMENT_METHOD) ?: Constants.PAYMENT_CREDIT_DEBIT

        binding.tvProcessingAmount.text = amount.toCurrencyString()
        binding.tvProcessingCard.text = "$cardType ****$cardLastFour"

        setupObservers()

        val request = TransactionRequest(
            amount = amount,
            transactionType = transactionType,
            cardNumber = cardNumber,
            cardLastFour = cardLastFour,
            cardType = cardType,
            paymentMethod = paymentMethod
        )
        viewModel.processTransaction(request)
    }

    private fun setupObservers() {
        viewModel.statusMessage.observe(this) { msg ->
            binding.tvProcessingStatus.text = msg
        }

        viewModel.state.observe(this) { state ->
            when (state) {
                ProcessingState.PROCESSING -> showProcessing()
                ProcessingState.APPROVED -> showApproved()
                ProcessingState.DECLINED -> showDeclined()
                ProcessingState.ERROR -> showError()
            }
        }

        var navigated = false
        viewModel.savedTransactionId.observe(this) { dbId ->
            if (dbId > 0 && !navigated) {
                navigated = true
                // Navigate to receipt after showing the result briefly
                binding.root.postDelayed({
                    val intent = Intent(this, ReceiptActivity::class.java).apply {
                        putExtra(Constants.EXTRA_DB_ID, dbId)
                        // FLAG_ACTIVITY_CLEAR_TOP ensures we don't pile up on top of CardEntryActivity
                        flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
                    }
                    startActivity(intent)
                    finish() // Close ProcessingActivity; CardEntryActivity was already finished
                }, Constants.RESULT_DISPLAY_DELAY_MS + 1500L)
            }
        }
    }

    private fun showProcessing() {
        binding.progressProcessing.visible()
        binding.ivResultIcon.gone()
        binding.tvResultText.gone()
    }

    private fun showApproved() {
        binding.progressProcessing.gone()
        binding.ivResultIcon.visible()
        binding.tvResultText.visible()
        binding.ivResultIcon.setImageResource(android.R.drawable.checkbox_on_background)
        binding.tvResultText.text = "APPROVED"
        binding.tvResultText.setTextColor(getColor(R.color.pos_success))
        vibrate(150L)
        Utils.playApprovalTone()
    }

    private fun showDeclined() {
        binding.progressProcessing.gone()
        binding.ivResultIcon.visible()
        binding.tvResultText.visible()
        binding.ivResultIcon.setImageResource(android.R.drawable.ic_delete)
        binding.tvResultText.text = "DECLINED"
        binding.tvResultText.setTextColor(getColor(R.color.pos_error))
        vibrate(300L)
        Utils.playDeclineTone()
    }

    private fun showError() {
        binding.progressProcessing.gone()
        binding.ivResultIcon.visible()
        binding.tvResultText.visible()
        binding.tvResultText.text = "ERROR"
        binding.tvResultText.setTextColor(getColor(R.color.pos_error))
    }
}
