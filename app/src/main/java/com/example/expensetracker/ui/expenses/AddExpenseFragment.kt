package com.example.expensetracker.ui.expenses

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.expensetracker.data.model.Expense
import com.example.expensetracker.data.model.Resource
import com.example.expensetracker.databinding.FragmentAddExpenseBinding
import com.example.expensetracker.utils.Constants
import com.example.expensetracker.utils.Validators
import com.example.expensetracker.utils.hide
import com.example.expensetracker.utils.show
import com.example.expensetracker.utils.toast
import com.example.expensetracker.viewmodel.ExpenseViewModel
import java.text.SimpleDateFormat
import java.util.*

class AddExpenseFragment : Fragment() {

    private var _binding: FragmentAddExpenseBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ExpenseViewModel by activityViewModels()

    private var selectedDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    private var editingExpenseId: String? = null
    private var isEditMode = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddExpenseBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupCategorySpinner()
        setupDatePicker()
        checkEditMode()
        setupSaveButton()
        observeOperationState()
    }

    private fun setupCategorySpinner() {
        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            Constants.CATEGORIES
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerCategory.adapter = adapter
    }

    private fun setupDatePicker() {
        // Show today's date as default
        binding.etDate.setText(
            SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())
        )

        binding.etDate.setOnClickListener {
            val cal = Calendar.getInstance()
            DatePickerDialog(
                requireContext(),
                { _, year, month, day ->
                    cal.set(year, month, day)
                    selectedDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(cal.time)
                    binding.etDate.setText(
                        SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(cal.time)
                    )
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
            ).show()
        }
    }

    private fun checkEditMode() {
        arguments?.let { args ->
            editingExpenseId = args.getString("expenseId")
            if (editingExpenseId != null) {
                isEditMode = true
                binding.tvTitle.text = "Edit Expense"
                binding.btnSave.text = "Update Expense"

                binding.etTitle.setText(args.getString("title", ""))
                binding.etAmount.setText(args.getDouble("amount").toString())
                binding.etNote.setText(args.getString("note", ""))

                val categoryIndex = Constants.CATEGORIES.indexOf(args.getString("category", ""))
                if (categoryIndex >= 0) binding.spinnerCategory.setSelection(categoryIndex)

                val storedDate = args.getString("date", "")
                if (storedDate.isNotEmpty()) {
                    selectedDate = storedDate
                    try {
                        val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(storedDate)
                        binding.etDate.setText(
                            SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(date!!)
                        )
                    } catch (e: Exception) { /* ignore */ }
                }
            }
        }
    }

    private fun setupSaveButton() {
        binding.btnSave.setOnClickListener { saveExpense() }
    }

    private fun saveExpense() {
        val title = binding.etTitle.text.toString().trim()
        val amountStr = binding.etAmount.text.toString().trim()
        val category = binding.spinnerCategory.selectedItem.toString()
        val note = binding.etNote.text.toString().trim()

        binding.tilTitle.error = null
        binding.tilAmount.error = null

        var valid = true

        if (!Validators.isNotEmpty(title)) {
            binding.tilTitle.error = "Title is required"
            valid = false
        }
        if (!Validators.isValidAmount(amountStr)) {
            binding.tilAmount.error = "Enter a valid amount"
            valid = false
        }

        if (!valid) return

        val expense = Expense(
            id = editingExpenseId ?: "",
            title = title,
            amount = amountStr.toDouble(),
            category = category,
            date = selectedDate,
            note = note
        )

        if (isEditMode) {
            viewModel.updateExpense(expense)
        } else {
            viewModel.addExpense(expense)
        }
    }

    private fun observeOperationState() {
        viewModel.operationState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is Resource.Loading -> {
                    binding.progressBar.show()
                    binding.btnSave.isEnabled = false
                }
                is Resource.Success -> {
                    binding.progressBar.hide()
                    requireContext().toast(if (isEditMode) "Expense updated!" else "Expense added!")
                    findNavController().navigateUp()
                }
                is Resource.Error -> {
                    binding.progressBar.hide()
                    binding.btnSave.isEnabled = true
                    requireContext().toast(state.message)
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}