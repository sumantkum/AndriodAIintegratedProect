package com.example.expensetracker.data.model

data class Expense(
    var id: String = "",
    var title: String = "",
    var amount: Double = 0.0,
    var category: String = "",
    var date: String = "",       // format: yyyy-MM-dd
    var note: String = "",
    var uid: String = "",
    var timestamp: Long = System.currentTimeMillis()
) {
    // No-arg constructor required by Firebase
    constructor() : this("", "", 0.0, "", "", "", "", 0L)
}