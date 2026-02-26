package com.example.expensetracker.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.expensetracker.data.model.Resource
import com.example.expensetracker.data.repository.AuthRepository
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {

    private val repository = AuthRepository()

    val loginState = MutableLiveData<Resource<FirebaseUser>>()
    val registerState = MutableLiveData<Resource<FirebaseUser>>()
    val resetState = MutableLiveData<Resource<Unit>>()

    val currentUser get() = repository.currentUser
    val isLoggedIn get() = repository.isLoggedIn

    fun login(email: String, password: String) {
        loginState.value = Resource.Loading
        viewModelScope.launch {
            loginState.value = repository.login(email, password)
        }
    }

    fun register(email: String, password: String, name: String) {
        registerState.value = Resource.Loading
        viewModelScope.launch {
            registerState.value = repository.register(email, password, name)
        }
    }

    fun sendPasswordReset(email: String) {
        resetState.value = Resource.Loading
        viewModelScope.launch {
            resetState.value = repository.sendPasswordReset(email)
        }
    }

    fun logout() = repository.logout()
}