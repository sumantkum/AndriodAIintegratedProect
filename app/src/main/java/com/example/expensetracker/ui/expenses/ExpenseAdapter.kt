package com.example.expensetracker.ui.expenses

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.expensetracker.data.model.Expense
import com.example.expensetracker.databinding.ItemExpenseBinding
import com.example.expensetracker.utils.formatCurrency
import com.example.expensetracker.utils.toDisplayDate

class ExpenseAdapter(
    private val onEdit: (Expense) -> Unit,
    private val onDelete: (Expense) -> Unit
) : ListAdapter<Expense, ExpenseAdapter.ExpenseViewHolder>(DiffCallback()) {

    inner class ExpenseViewHolder(private val binding: ItemExpenseBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(expense: Expense) {
            binding.apply {
                tvTitle.text = expense.title
                tvAmount.text = expense.amount.formatCurrency()
                tvCategory.text = expense.category
                tvDate.text = expense.date.toDisplayDate()
                tvNote.text = expense.note.ifEmpty { "" }

                // Category emoji icon
                tvCategoryIcon.text = getCategoryEmoji(expense.category)

                // Card elevation animation on bind
                root.animate().scaleX(1f).scaleY(1f).setDuration(200).start()

                btnEdit.setOnClickListener { onEdit(expense) }
                btnDelete.setOnClickListener { onDelete(expense) }
            }
        }
    }

    private fun getCategoryEmoji(category: String): String = when (category) {
        "Food & Dining" -> "🍽️"
        "Shopping" -> "🛍️"
        "Transport" -> "🚗"
        "Health" -> "💊"
        "Entertainment" -> "🎬"
        "Bills & Utilities" -> "💡"
        "Travel" -> "✈️"
        "Education" -> "📚"
        "Personal Care" -> "💆"
        else -> "💰"
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExpenseViewHolder {
        val binding = ItemExpenseBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ExpenseViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ExpenseViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class DiffCallback : DiffUtil.ItemCallback<Expense>() {
        override fun areItemsTheSame(oldItem: Expense, newItem: Expense) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Expense, newItem: Expense) = oldItem == newItem
    }
}