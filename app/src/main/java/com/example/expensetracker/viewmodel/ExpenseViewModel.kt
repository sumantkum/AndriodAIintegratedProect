package com.example.expensetracker.viewmodel

import androidx.lifecycle.*
import com.example.expensetracker.data.model.Expense
import com.example.expensetracker.data.model.Resource
import com.example.expensetracker.data.repository.ExpenseRepository
import kotlinx.coroutines.launch

class ExpenseViewModel : ViewModel() {

    private val repository = ExpenseRepository()

    val expenses: LiveData<Resource<List<Expense>>> = repository.expensesLiveData

    val operationState = MutableLiveData<Resource<Unit>>()

    // Search/filter query
    private val searchQuery = MutableLiveData<String>("")
    private val filterCategory = MutableLiveData<String>("All")

    val filteredExpenses: LiveData<List<Expense>> = MediatorLiveData<List<Expense>>().apply {
        fun update() {
            val list = (expenses.value as? Resource.Success)?.data ?: return
            val query = searchQuery.value?.lowercase() ?: ""
            val cat = filterCategory.value ?: "All"
            value = list.filter { expense ->
                val matchQuery = query.isEmpty() ||
                        expense.title.lowercase().contains(query) ||
                        expense.category.lowercase().contains(query)
                val matchCat = cat == "All" || expense.category == cat
                matchQuery && matchCat
            }
        }
        addSource(expenses) { update() }
        addSource(searchQuery) { update() }
        addSource(filterCategory) { update() }
    }

    // Dashboard stats
    val totalExpense: LiveData<Double> = expenses.map { res ->
        (res as? Resource.Success)?.data?.sumOf { it.amount } ?: 0.0
    }

    val monthlyExpense: LiveData<Double> = expenses.map { res ->
        val list = (res as? Resource.Success)?.data ?: return@map 0.0
        val currentMonth = java.text.SimpleDateFormat("yyyy-MM", java.util.Locale.getDefault())
            .format(java.util.Date())
        list.filter { it.date.startsWith(currentMonth) }.sumOf { it.amount }
    }

    val categoryBreakdown: LiveData<Map<String, Double>> = expenses.map { res ->
        (res as? Resource.Success)?.data
            ?.groupBy { it.category }
            ?.mapValues { entry -> entry.value.sumOf { it.amount } }
            ?: emptyMap()
    }

    val monthlyTrend: LiveData<Map<String, Double>> = expenses.map { res ->
        (res as? Resource.Success)?.data
            ?.groupBy { it.date.take(7) }  // yyyy-MM
            ?.mapValues { entry -> entry.value.sumOf { it.amount } }
            ?.toSortedMap()
            ?: emptyMap()
    }

    fun startListening() = repository.startListening()
    fun stopListening() = repository.stopListening()

    fun setSearch(query: String) { searchQuery.value = query }
    fun setFilter(category: String) { filterCategory.value = category }

    fun addExpense(expense: Expense) {
        operationState.value = Resource.Loading
        viewModelScope.launch {
            operationState.value = repository.addExpense(expense)
        }
    }

    fun updateExpense(expense: Expense) {
        operationState.value = Resource.Loading
        viewModelScope.launch {
            operationState.value = repository.updateExpense(expense)
        }
    }

    fun deleteExpense(expenseId: String) {
        operationState.value = Resource.Loading
        viewModelScope.launch {
            operationState.value = repository.deleteExpense(expenseId)
        }
    }

    override fun onCleared() {
        super.onCleared()
        repository.stopListening()
    }
}