package com.example.expensetracker.utils

object Validators {

    fun isValidEmail(email: String): Boolean =
        android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()

    fun isValidPassword(password: String): Boolean = password.length >= 6

    fun isValidAmount(amount: String): Boolean =
        amount.toDoubleOrNull()?.let { it > 0 } ?: false

    fun isNotEmpty(value: String): Boolean = value.trim().isNotEmpty()
}

object Constants {
    val CATEGORIES = listOf(
        "Food & Dining",
        "Shopping",
        "Transport",
        "Health",
        "Entertainment",
        "Bills & Utilities",
        "Travel",
        "Education",
        "Personal Care",
        "Other"
    )

    const val DATE_FORMAT_DISPLAY = "dd MMM yyyy"
    const val DATE_FORMAT_STORAGE = "yyyy-MM-dd"
}