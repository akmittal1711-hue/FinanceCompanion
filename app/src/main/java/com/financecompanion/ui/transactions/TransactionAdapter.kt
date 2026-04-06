package com.financecompanion.ui.transactions

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.financecompanion.R
import com.financecompanion.data.local.entity.Transaction
import com.financecompanion.data.local.entity.TransactionType
import com.financecompanion.databinding.ItemTransactionBinding
import com.financecompanion.utils.formatCurrency
import com.financecompanion.utils.toFormattedDate

class TransactionAdapter(
    private val onItemClick: (Transaction) -> Unit
) : ListAdapter<Transaction, TransactionAdapter.ViewHolder>(DiffCallback()) {

    inner class ViewHolder(private val binding: ItemTransactionBinding)
        : RecyclerView.ViewHolder(binding.root) {

        fun bind(t: Transaction) {
            binding.tvEmoji.text    = t.category.emoji
            binding.tvCategory.text = t.category.displayName
            binding.tvNote.text     = t.note.ifBlank { t.category.displayName }
            binding.tvDate.text     = t.date.toFormattedDate()

            val isIncome = t.type == TransactionType.INCOME
            binding.tvAmount.text = (if (isIncome) "+ " else "- ") + t.amount.formatCurrency()
            binding.tvAmount.setTextColor(
                ContextCompat.getColor(
                    binding.root.context,
                    if (isIncome) R.color.income_green else R.color.expense_red
                )
            )
            binding.root.setOnClickListener { onItemClick(t) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        ViewHolder(ItemTransactionBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: ViewHolder, position: Int) =
        holder.bind(getItem(position))

    class DiffCallback : DiffUtil.ItemCallback<Transaction>() {
        override fun areItemsTheSame(a: Transaction, b: Transaction) = a.id == b.id
        override fun areContentsTheSame(a: Transaction, b: Transaction) = a == b
    }
}