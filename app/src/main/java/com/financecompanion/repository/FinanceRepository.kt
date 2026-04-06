package com.financecompanion.repository

import com.financecompanion.data.local.dao.DatabaseHelper
import com.financecompanion.data.local.entity.SavingsGoal
import com.financecompanion.data.local.entity.Transaction
import com.financecompanion.data.local.entity.TransactionCategory
import com.financecompanion.data.local.entity.TransactionType

class FinanceRepository(private val db: DatabaseHelper) {

    fun getAllTransactions() = db.getAllTransactions()
    fun getRecentTransactions(limit: Int = 10) = db.getAllTransactions().take(limit)
    fun getTransactionById(id: Long) = db.getTransactionById(id)
    fun searchTransactions(query: String) = db.searchTransactions(query)
    fun getTransactionsByDateRange(start: Long, end: Long) = db.getTransactionsByDateRange(start, end)
    fun getTotalIncome() = db.getTotalByType(TransactionType.INCOME)
    fun getTotalExpenses() = db.getTotalByType(TransactionType.EXPENSE)
    fun getTotalByCategory(category: TransactionCategory) = db.getTotalByCategory(category)
    fun insertTransaction(t: Transaction) = db.insertTransaction(t)
    fun updateTransaction(t: Transaction) = db.updateTransaction(t)
    fun deleteTransaction(id: Long) = db.deleteTransaction(id)

    fun getAllGoals() = db.getAllGoals()
    fun getGoalForMonth(monthYear: String) = db.getGoalForMonth(monthYear)
    fun insertGoal(g: SavingsGoal) = db.insertGoal(g)
    fun updateGoal(g: SavingsGoal) = db.updateGoal(g)
    fun deleteGoal(id: Long) = db.deleteGoal(id)
}