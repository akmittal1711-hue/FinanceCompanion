package com.financecompanion.data.local.entity

enum class TransactionType { INCOME, EXPENSE }

enum class TransactionCategory(val displayName: String, val emoji: String) {
    FOOD("Food & Dining", "🍔"),
    TRANSPORT("Transport", "🚗"),
    SHOPPING("Shopping", "🛍️"),
    ENTERTAINMENT("Entertainment", "🎮"),
    HEALTH("Health", "💊"),
    BILLS("Bills & Utilities", "🏠"),
    SALARY("Salary", "💼"),
    FREELANCE("Freelance", "💻"),
    INVESTMENT("Investment", "📈"),
    OTHER("Other", "📦")
}

data class Transaction(
    val id: Long = 0,
    val amount: Double,
    val type: TransactionType,
    val category: TransactionCategory,
    val note: String = "",
    val date: Long = System.currentTimeMillis()
)