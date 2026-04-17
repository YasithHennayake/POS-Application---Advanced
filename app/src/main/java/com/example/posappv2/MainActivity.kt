package com.example.posappv2

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.posappv2.core.Constants
import com.example.posappv2.core.Utils
import com.example.posappv2.core.toCurrencyString
import com.example.posappv2.core.vibrate
import com.example.posappv2.data.database.AppDatabase
import com.example.posappv2.data.repository.SettingsRepository
import com.example.posappv2.data.repository.TransactionRepository
import com.example.posappv2.databinding.ActivityMainBinding
import com.example.posappv2.ui.CardEntryActivity
import com.example.posappv2.ui.HistoryActivity
import com.example.posappv2.ui.SettingsActivity
import com.example.posappv2.viewmodels.MainViewModel
import com.example.posappv2.viewmodels.ViewModelFactory

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val viewModel: MainViewModel by viewModels {
        val db = AppDatabase.getInstance(applicationContext)
        ViewModelFactory(
            TransactionRepository(db.transactionDao()),
            SettingsRepository(db.settingsDao())
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupObservers()
        setupNumpad()
        setupTransactionTypeButtons()
        setupPaymentMethodButtons()
        setupActionButtons()
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshSettings()
        viewModel.loadDailySummary()
    }

    // ─── Observers ────────────────────────────────────────────────────────────

    private fun setupObservers() {
        viewModel.displayAmount.observe(this) { amount ->
            binding.tvAmountDisplay.text = "$$amount"
        }

        viewModel.settings.observe(this) { settings ->
            settings?.let {
                binding.tvMerchantName.text = it.merchantName
                binding.tvTerminalId.text = "Terminal: ${it.terminalId}"
            }
        }

        viewModel.dailyCount.observe(this) { count ->
            binding.tvDailyCount.text = "$count txns today"
        }

        viewModel.dailyTotal.observe(this) { total ->
            binding.tvDailyTotal.text = total.toCurrencyString()
        }

        viewModel.selectedTransactionType.observe(this) { type ->
            updateTransactionTypeUI(type)
        }

        viewModel.selectedPaymentMethod.observe(this) { method ->
            updatePaymentMethodUI(method)
        }
    }

    // ─── Numpad Setup ─────────────────────────────────────────────────────────

    private fun setupNumpad() {
        // Map each button to the digit it represents (order matches layout rows 1-9, 0)
        val digitMap = mapOf(
            binding.btn1 to "1", binding.btn2 to "2", binding.btn3 to "3",
            binding.btn4 to "4", binding.btn5 to "5", binding.btn6 to "6",
            binding.btn7 to "7", binding.btn8 to "8", binding.btn9 to "9",
            binding.btn0 to "0"
        )

        digitMap.forEach { (button, digit) ->
            button.setOnClickListener {
                vibrate(30L)
                Utils.playKeyTone()
                viewModel.appendDigit(digit)
            }
        }

        binding.btnDecimal.setOnClickListener {
            vibrate(30L)
            viewModel.appendDecimal()
        }

        binding.btnClear.setOnClickListener {
            vibrate(30L)
            viewModel.clearLastDigit()
        }

        binding.btnClearAll.setOnClickListener {
            vibrate(50L)
            viewModel.clearAll()
        }
    }

    // ─── Transaction Type Buttons ─────────────────────────────────────────────

    private fun setupTransactionTypeButtons() {
        binding.btnSale.setOnClickListener {
            vibrate(30L)
            viewModel.setTransactionType(Constants.TXN_TYPE_SALE)
        }
        binding.btnRefund.setOnClickListener {
            vibrate(30L)
            viewModel.setTransactionType(Constants.TXN_TYPE_REFUND)
        }
        binding.btnBalance.setOnClickListener {
            vibrate(30L)
            viewModel.setTransactionType(Constants.TXN_TYPE_BALANCE)
        }
    }

    private fun updateTransactionTypeUI(type: String) {
        applySelectionStyle(binding.btnSale,    type == Constants.TXN_TYPE_SALE)
        applySelectionStyle(binding.btnRefund,  type == Constants.TXN_TYPE_REFUND)
        applySelectionStyle(binding.btnBalance, type == Constants.TXN_TYPE_BALANCE)
    }

    // ─── Payment Method Buttons ───────────────────────────────────────────────

    private fun setupPaymentMethodButtons() {
        binding.btnCredit.setOnClickListener {
            vibrate(30L)
            viewModel.setPaymentMethod(Constants.PAYMENT_CREDIT_DEBIT)
        }
        binding.btnContactless.setOnClickListener {
            vibrate(30L)
            viewModel.setPaymentMethod(Constants.PAYMENT_CONTACTLESS)
        }
    }

    private fun updatePaymentMethodUI(method: String) {
        applySelectionStyle(binding.btnCredit,      method == Constants.PAYMENT_CREDIT_DEBIT)
        applySelectionStyle(binding.btnContactless, method == Constants.PAYMENT_CONTACTLESS)
    }

    /**
     * Apply selected / unselected visual style to a Material Button.
     * We bypass isSelected (which Material Button ignores for backgroundTint)
     * and directly tint the background and change the text colour.
     */
    private fun applySelectionStyle(button: Button, selected: Boolean) {
        val bgColor  = ContextCompat.getColor(this,
            if (selected) R.color.pos_primary else R.color.pos_surface_variant)
        val txtColor = ContextCompat.getColor(this,
            if (selected) R.color.white else R.color.pos_text_primary)
        val strokeColor = ContextCompat.getColor(this,
            if (selected) R.color.pos_primary_light else R.color.pos_divider)

        button.backgroundTintList = ColorStateList.valueOf(bgColor)
        button.setTextColor(txtColor)
    }

    // ─── Action Buttons ───────────────────────────────────────────────────────

    private fun setupActionButtons() {
        binding.btnCharge.setOnClickListener {
            val amount = viewModel.getAmount()
            if (amount <= 0.0) {
                vibrate(100L)
                binding.tvAmountDisplay.text = "Enter Amount"
                binding.tvAmountDisplay.postDelayed({
                    binding.tvAmountDisplay.text = "$${viewModel.displayAmount.value}"
                }, 1500)
                return@setOnClickListener
            }
            vibrate(50L)
            val intent = Intent(this, CardEntryActivity::class.java).apply {
                putExtra(Constants.EXTRA_AMOUNT, amount)
                putExtra(Constants.EXTRA_TRANSACTION_TYPE, viewModel.selectedTransactionType.value)
                putExtra(Constants.EXTRA_PAYMENT_METHOD, viewModel.selectedPaymentMethod.value)
            }
            startActivity(intent)
            viewModel.clearAll()
        }

        binding.btnHistory.setOnClickListener {
            vibrate(30L)
            startActivity(Intent(this, HistoryActivity::class.java))
        }

        binding.btnSettings.setOnClickListener {
            vibrate(30L)
            startActivity(Intent(this, SettingsActivity::class.java))
        }
    }
}
