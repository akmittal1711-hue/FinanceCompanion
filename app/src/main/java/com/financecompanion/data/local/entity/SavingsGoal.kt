package com.financecompanion.data.local.entity

data class SavingsGoal(
    val id: Long = 0,
    val title: String,
    val targetAmount: Double,
    val currentAmount: Double = 0.0,
    val monthYear: String,
    val createdAt: Long = System.currentTimeMillis()
) {
    val progressPercent: Int
        get() = if (targetAmount > 0)
            ((currentAmount / targetAmount) * 100).toInt().coerceAtMost(100)
        else 0

    val isCompleted: Boolean
        get() = currentAmount >= targetAmount
}