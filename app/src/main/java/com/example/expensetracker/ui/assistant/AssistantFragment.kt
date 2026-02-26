package com.example.expensetracker.ui.assistant

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.example.expensetracker.data.model.Resource
import com.example.expensetracker.databinding.FragmentAssistantBinding
import com.example.expensetracker.viewmodel.ExpenseViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class AssistantFragment : Fragment() {

    private var _binding: FragmentAssistantBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ExpenseViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAssistantBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnAsk.setOnClickListener {
            val question = binding.etQuestion.text.toString().trim()
            if (question.isNotEmpty()) {
                processQuestion(question)
                binding.etQuestion.text?.clear()
            }
        }

        // Suggestion chips
        setupSuggestions()
    }

    private fun setupSuggestions() {
        val suggestions = listOf(
            "How much did I spend this month?",
            "What's my biggest expense category?",
            "Show spending tips",
            "Am I overspending?"
        )
        suggestions.forEach { suggestion ->
            val chip = com.google.android.material.chip.Chip(requireContext()).apply {
                text = suggestion
                isCheckable = false
                setOnClickListener { processQuestion(suggestion) }
            }
            binding.chipGroupSuggestions.addView(chip)
        }
    }

    private fun processQuestion(question: String) {
        appendMessage("You: $question", isUser = true)

        val expenses = (viewModel.expenses.value as? Resource.Success)?.data ?: emptyList()
        val totalExpense = expenses.sumOf { it.amount }
        val monthlyExpense = viewModel.monthlyExpense.value ?: 0.0
        val topCategory = expenses.groupBy { it.category }
            .maxByOrNull { it.value.sumOf { e -> e.amount } }?.key ?: "N/A"

        // Local AI-like response based on expense data
        val response = when {
            question.contains("month", ignoreCase = true) ->
                "📊 This month you've spent ₹%.2f. ${getSpendingAdvice(monthlyExpense)}".format(monthlyExpense)

            question.contains("total", ignoreCase = true) || question.contains("overall", ignoreCase = true) ->
                "💰 Your total recorded expenses are ₹%.2f across ${expenses.size} transactions.".format(totalExpense)

            question.contains("biggest") || question.contains("most") || question.contains("category") ->
                "🏆 Your biggest spending category is **$topCategory**. Consider reviewing expenses there."

            question.contains("tip") || question.contains("advice") || question.contains("suggest") ->
                getFinanceTip()

            question.contains("overspend") || question.contains("budget") ->
                if (monthlyExpense > 20000)
                    "⚠️ Your monthly spending of ₹%.2f seems high. Try setting a budget limit!".format(monthlyExpense)
                else
                    "✅ Your monthly spending of ₹%.2f looks reasonable. Keep tracking!".format(monthlyExpense)

            else ->
                "I can help you analyze your expenses! Ask me about your monthly spending, category breakdown, or tips to save money. 💡"
        }

        lifecycleScope.launch {
            delay(500) // Simulate thinking
            appendMessage("🤖 Assistant: $response", isUser = false)
        }
    }

    private fun getSpendingAdvice(amount: Double): String = when {
        amount > 30000 -> "That's quite high! Consider cutting back on non-essentials."
        amount > 15000 -> "You're spending moderately. Watch for unnecessary expenses."
        else -> "Great job keeping expenses low! 🎉"
    }

    private fun getFinanceTip(): String {
        val tips = listOf(
            "💡 Try the 50/30/20 rule: 50% needs, 30% wants, 20% savings.",
            "💡 Track daily expenses to identify spending patterns.",
            "💡 Cancel unused subscriptions — they add up!",
            "💡 Cook at home more often to reduce Food & Dining costs.",
            "💡 Set monthly budget limits for each category.",
            "💡 Build an emergency fund of 3-6 months of expenses."
        )
        return tips.random()
    }

    private fun appendMessage(message: String, isUser: Boolean) {
        val current = binding.tvChat.text.toString()
        val separator = if (current.isNotEmpty()) "\n\n" else ""
        binding.tvChat.text = "$current$separator$message"
        binding.scrollView.post { binding.scrollView.fullScroll(View.FOCUS_DOWN) }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}