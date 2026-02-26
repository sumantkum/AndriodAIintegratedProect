package com.example.expensetracker.data.repository

import androidx.lifecycle.MutableLiveData
import com.example.expensetracker.data.model.Expense
import com.example.expensetracker.data.model.Resource
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import kotlinx.coroutines.tasks.await

class ExpenseRepository {

    private val auth = FirebaseAuth.getInstance()
    private val database = FirebaseDatabase.getInstance()

    private val uid get() = auth.currentUser?.uid ?: throw IllegalStateException("User not logged in")

    // Reference: expenses/{uid}/
    private fun expensesRef() = database.getReference("expenses").child(uid)

    // LiveData that mirrors Firebase
    val expensesLiveData = MutableLiveData<Resource<List<Expense>>>()

    private var listener: ValueEventListener? = null

    fun startListening() {
        expensesLiveData.postValue(Resource.Loading)
        listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = mutableListOf<Expense>()
                for (child in snapshot.children) {
                    child.getValue(Expense::class.java)?.let { list.add(it) }
                }
                // Sort by timestamp descending
                list.sortByDescending { it.timestamp }
                expensesLiveData.postValue(Resource.Success(list))
            }

            override fun onCancelled(error: DatabaseError) {
                expensesLiveData.postValue(Resource.Error(error.message))
            }
        }
        expensesRef().addValueEventListener(listener!!)
    }

    fun stopListening() {
        listener?.let { expensesRef().removeEventListener(it) }
    }

    suspend fun addExpense(expense: Expense): Resource<Unit> {
        return try {
            val ref = expensesRef().push()
            val id = ref.key ?: throw Exception("Failed to generate ID")
            val expenseWithId = expense.copy(id = id, uid = uid)
            ref.setValue(expenseWithId).await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to add expense")
        }
    }

    suspend fun updateExpense(expense: Expense): Resource<Unit> {
        return try {
            expensesRef().child(expense.id).setValue(expense).await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to update expense")
        }
    }

    suspend fun deleteExpense(expenseId: String): Resource<Unit> {
        return try {
            expensesRef().child(expenseId).removeValue().await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to delete expense")
        }
    }
}