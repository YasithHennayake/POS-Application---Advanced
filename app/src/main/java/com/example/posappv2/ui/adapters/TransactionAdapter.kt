package com.example.posappv2.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.posappv2.R
import com.example.posappv2.core.Constants
import com.example.posappv2.core.toCurrencyString
import com.example.posappv2.core.toDateTimeString
import com.example.posappv2.data.database.entities.TransactionEntity
import com.example.posappv2.databinding.ItemTransactionBinding

class TransactionAdapter(
    private val onItemClick: (TransactionEntity) -> Unit
) : ListAdapter<TransactionEntity, TransactionAdapter.TransactionViewHolder>(DIFF_CALLBACK) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransactionViewHolder {
        val binding = ItemTransactionBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return TransactionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TransactionViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class TransactionViewHolder(
        private val binding: ItemTransactionBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(txn: TransactionEntity) {
            with(binding) {
                tvItemTxnId.text = txn.transactionId
                tvItemAmount.text = txn.amount.toCurrencyString()
                tvItemCard.text = "${txn.cardType}  ****${txn.cardLastFour}"
                tvItemDateTime.text = txn.timestamp.toDateTimeString()
                tvItemType.text = txn.transactionType

                // Status badge
                tvItemStatus.text = txn.status
                when (txn.status) {
                    Constants.STATUS_APPROVED -> {
                        tvItemStatus.setTextColor(root.context.getColor(R.color.pos_success))
                        tvItemStatus.setBackgroundResource(R.drawable.bg_status_approved)
                    }
                    Constants.STATUS_DECLINED -> {
                        tvItemStatus.setTextColor(root.context.getColor(R.color.pos_error))
                        tvItemStatus.setBackgroundResource(R.drawable.bg_status_declined)
                    }
                    Constants.STATUS_VOIDED -> {
                        tvItemStatus.setTextColor(root.context.getColor(R.color.pos_text_secondary))
                        tvItemStatus.setBackgroundResource(R.drawable.bg_status_voided)
                    }
                }

                root.setOnClickListener { onItemClick(txn) }
            }
        }
    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<TransactionEntity>() {
            override fun areItemsTheSame(old: TransactionEntity, new: TransactionEntity) =
                old.id == new.id

            override fun areContentsTheSame(old: TransactionEntity, new: TransactionEntity) =
                old == new
        }
    }
}
