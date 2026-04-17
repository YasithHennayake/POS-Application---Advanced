package com.example.posappv2.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.posappv2.R
import com.example.posappv2.core.Constants
import com.example.posappv2.core.gone
import com.example.posappv2.core.toCurrencyString
import com.example.posappv2.core.toDateString
import com.example.posappv2.core.toTimeString
import com.example.posappv2.core.vibrate
import com.example.posappv2.core.visible
import com.example.posappv2.data.database.AppDatabase
import com.example.posappv2.data.database.entities.TransactionEntity
import com.example.posappv2.data.repository.SettingsRepository
import com.example.posappv2.data.repository.TransactionRepository
import com.example.posappv2.databinding.ActivityReceiptBinding
import com.example.posappv2.viewmodels.ReceiptViewModel
import com.example.posappv2.viewmodels.ViewModelFactory

class ReceiptActivity : AppCompatActivity() {

    private lateinit var binding: ActivityReceiptBinding

    private val viewModel: ReceiptViewModel by viewModels {
        val db = AppDatabase.getInstance(applicationContext)
        ViewModelFactory(
            TransactionRepository(db.transactionDao()),
            SettingsRepository(db.settingsDao())
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityReceiptBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val dbId = intent.getLongExtra(Constants.EXTRA_DB_ID, -1L)
        val txnId = intent.getStringExtra(Constants.EXTRA_TRANSACTION_ID)

        when {
            dbId > 0 -> viewModel.loadTransaction(dbId)
            txnId != null -> viewModel.loadTransactionByTxnId(txnId)
        }

        setupObservers()
        setupButtons()
    }

    private fun setupObservers() {
        viewModel.transaction.observe(this) { txn ->
            txn?.let { displayReceipt(it) }
        }

        viewModel.voidSuccess.observe(this) { success ->
            if (success) {
                vibrate(100L)
                android.widget.Toast.makeText(this, "Transaction voided successfully", android.widget.Toast.LENGTH_SHORT).show()
                viewModel.transaction.observe(this) { txn ->
                    txn?.let { displayReceipt(it) }
                }
            }
        }
    }

    private fun displayReceipt(txn: TransactionEntity) {
        // Status badge
        when (txn.status) {
            Constants.STATUS_APPROVED -> {
                binding.tvStatus.text = "APPROVED"
                binding.tvStatus.setTextColor(getColor(R.color.pos_success))
                binding.viewStatusBg.setBackgroundColor(getColor(R.color.pos_success_bg))
            }
            Constants.STATUS_DECLINED -> {
                binding.tvStatus.text = "DECLINED"
                binding.tvStatus.setTextColor(getColor(R.color.pos_error))
                binding.viewStatusBg.setBackgroundColor(getColor(R.color.pos_error_bg))
            }
            Constants.STATUS_VOIDED -> {
                binding.tvStatus.text = "VOIDED"
                binding.tvStatus.setTextColor(getColor(R.color.pos_text_secondary))
                binding.viewStatusBg.setBackgroundColor(getColor(R.color.pos_surface))
            }
        }

        // Merchant Info
        binding.tvReceiptMerchant.text = txn.merchantName
        binding.tvReceiptMerchantId.text = "Merchant: ${txn.merchantId}"
        binding.tvReceiptTerminalId.text = "Terminal: ${txn.terminalId}"

        // Transaction Details
        binding.tvReceiptTxnId.text = txn.transactionId
        binding.tvReceiptDate.text = txn.timestamp.toDateString()
        binding.tvReceiptTime.text = txn.timestamp.toTimeString()
        binding.tvReceiptAmount.text = txn.amount.toCurrencyString()
        binding.tvReceiptCardType.text = "${txn.cardType}  ****${txn.cardLastFour}"
        binding.tvReceiptTxnType.text = txn.transactionType
        binding.tvReceiptPaymentMethod.text = txn.paymentMethod

        // Show void button only for approved non-voided transactions
        if (txn.status == Constants.STATUS_APPROVED && !txn.isVoided) {
            binding.btnVoid.visible()
        } else {
            binding.btnVoid.gone()
        }
    }

    private fun setupButtons() {
        binding.btnNewTransaction.setOnClickListener {
            vibrate(40L)
            val intent = Intent(this, com.example.posappv2.MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            startActivity(intent)
            finish()
        }

        binding.btnPrintReceipt.setOnClickListener {
            vibrate(30L)
            android.widget.Toast.makeText(this, "Printing receipt... (simulated)", android.widget.Toast.LENGTH_SHORT).show()
        }

        binding.btnEmailReceipt.setOnClickListener {
            vibrate(30L)
            android.widget.Toast.makeText(this, "Email receipt sent (simulated)", android.widget.Toast.LENGTH_SHORT).show()
        }

        binding.btnVoid.setOnClickListener {
            vibrate(50L)
            AlertDialog.Builder(this)
                .setTitle("Void Transaction")
                .setMessage("Are you sure you want to void this transaction?")
                .setPositiveButton("Yes, Void") { _, _ ->
                    viewModel.voidTransaction()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }
}
