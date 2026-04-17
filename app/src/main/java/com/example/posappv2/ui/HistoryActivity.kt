package com.example.posappv2.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.posappv2.core.Constants
import com.example.posappv2.core.toCurrencyString
import com.example.posappv2.core.vibrate
import com.example.posappv2.data.database.AppDatabase
import com.example.posappv2.data.repository.SettingsRepository
import com.example.posappv2.data.repository.TransactionRepository
import com.example.posappv2.databinding.ActivityHistoryBinding
import com.example.posappv2.ui.adapters.TransactionAdapter
import com.example.posappv2.viewmodels.HistoryViewModel
import com.example.posappv2.viewmodels.ViewModelFactory

class HistoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHistoryBinding
    private lateinit var adapter: TransactionAdapter

    private val viewModel: HistoryViewModel by viewModels {
        val db = AppDatabase.getInstance(applicationContext)
        ViewModelFactory(
            TransactionRepository(db.transactionDao()),
            SettingsRepository(db.settingsDao())
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupFilterChips()
        setupObservers()
        setupButtons()

        viewModel.loadDailySummary()
    }

    private fun setupRecyclerView() {
        adapter = TransactionAdapter { transaction ->
            vibrate(30L)
            val intent = Intent(this, ReceiptActivity::class.java).apply {
                putExtra(Constants.EXTRA_DB_ID, transaction.id)
            }
            startActivity(intent)
        }
        binding.rvTransactions.apply {
            layoutManager = LinearLayoutManager(this@HistoryActivity)
            adapter = this@HistoryActivity.adapter
            setHasFixedSize(true)
        }
    }

    private fun setupFilterChips() {
        binding.chipAll.setOnClickListener {
            vibrate(20L)
            viewModel.setFilter(Constants.FILTER_ALL)
        }
        binding.chipToday.setOnClickListener {
            vibrate(20L)
            viewModel.setFilter(Constants.FILTER_TODAY)
        }
        binding.chipApproved.setOnClickListener {
            vibrate(20L)
            viewModel.setFilter(Constants.FILTER_APPROVED)
        }
        binding.chipDeclined.setOnClickListener {
            vibrate(20L)
            viewModel.setFilter(Constants.FILTER_DECLINED)
        }
    }

    private fun setupObservers() {
        viewModel.transactions.observe(this) { transactions ->
            adapter.submitList(transactions)
            binding.tvEmptyState.visibility = if (transactions.isEmpty())
                android.view.View.VISIBLE else android.view.View.GONE
        }

        viewModel.dailyTotal.observe(this) { total ->
            binding.tvSummaryTotal.text = "Today's Total: ${total.toCurrencyString()}"
        }

        viewModel.dailyCount.observe(this) { count ->
            binding.tvSummaryCount.text = "$count approved transactions today"
        }

        viewModel.activeFilter.observe(this) { filter ->
            // Update chip selection UI
            binding.chipAll.isChecked = (filter == Constants.FILTER_ALL)
            binding.chipToday.isChecked = (filter == Constants.FILTER_TODAY)
            binding.chipApproved.isChecked = (filter == Constants.FILTER_APPROVED)
            binding.chipDeclined.isChecked = (filter == Constants.FILTER_DECLINED)
        }
    }

    private fun setupButtons() {
        binding.btnBack.setOnClickListener {
            vibrate(30L)
            finish()
        }
    }
}
