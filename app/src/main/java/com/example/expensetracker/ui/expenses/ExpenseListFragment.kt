package com.example.expensetracker.ui.expenses

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.expensetracker.R
import com.example.expensetracker.data.model.Expense
import com.example.expensetracker.data.model.Resource
import com.example.expensetracker.databinding.FragmentExpenseListBinding
import com.example.expensetracker.utils.Constants
import com.example.expensetracker.utils.hide
import com.example.expensetracker.utils.show
import com.example.expensetracker.viewmodel.ExpenseViewModel
import com.google.android.material.chip.Chip

class ExpenseListFragment : Fragment() {

    private var _binding: FragmentExpenseListBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ExpenseViewModel by activityViewModels()
    private lateinit var adapter: ExpenseAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentExpenseListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupSearch()
        setupCategoryChips()
        observeExpenses()
    }

    private fun setupRecyclerView() {
        adapter = ExpenseAdapter(
            onEdit = { expense ->
                val bundle = Bundle().apply {
                    putString("expenseId", expense.id)
                    putString("title", expense.title)
                    putDouble("amount", expense.amount)
                    putString("category", expense.category)
                    putString("date", expense.date)
                    putString("note", expense.note)
                }
                findNavController().navigate(R.id.action_expenseList_to_addExpense, bundle)
            },
            onDelete = { expense ->
                showDeleteDialog(expense)
            }
        )
        binding.recyclerView.adapter = adapter
    }

    private fun showDeleteDialog(expense: Expense) {
        com.google.android.material.dialog.MaterialAlertDialogBuilder(requireContext())
            .setTitle("Delete Expense")
            .setMessage("Are you sure you want to delete \"${expense.title}\"?")
            .setPositiveButton("Delete") { _, _ ->
                viewModel.deleteExpense(expense.id)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun setupSearch() {
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?) = true
            override fun onQueryTextChange(newText: String?): Boolean {
                viewModel.setSearch(newText ?: "")
                return true
            }
        })
    }

    private fun setupCategoryChips() {
        val categories = listOf("All") + Constants.CATEGORIES
        categories.forEach { cat ->
            val chip = Chip(requireContext()).apply {
                text = cat
                isCheckable = true
                isChecked = cat == "All"
                setOnClickListener { viewModel.setFilter(cat) }
            }
            binding.chipGroupCategory.addView(chip)
        }
    }

    private fun observeExpenses() {
        viewModel.expenses.observe(viewLifecycleOwner) { state ->
            when (state) {
                is Resource.Loading -> binding.progressBar.show()
                is Resource.Success -> binding.progressBar.hide()
                is Resource.Error -> {
                    binding.progressBar.hide()
                }
            }
        }

        viewModel.filteredExpenses.observe(viewLifecycleOwner) { expenses ->
            adapter.submitList(expenses)
            if (expenses.isEmpty()) {
                binding.tvEmpty.show()
                binding.recyclerView.hide()
            } else {
                binding.tvEmpty.hide()
                binding.recyclerView.show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}