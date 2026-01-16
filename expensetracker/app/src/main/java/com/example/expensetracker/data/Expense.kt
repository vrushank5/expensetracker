package com.example.expensetracker.data



data class Expense(
    val id: Int = 0,
    val userId: Int,
    val type: String,
    val date: String,
    val notes: String,
    val amount: Double,
    val category: String
)
