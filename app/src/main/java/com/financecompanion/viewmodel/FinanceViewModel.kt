package com.financecompanion.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.financecompanion.data.local.dao.DatabaseHelper
import com.financecompanion.data.local.entity.SavingsGoal
import com.financecompanion.data.local.entity.Transaction
import com.financecompanion.data.local.entity.TransactionCategory
import com.financecompanion.repository.FinanceRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class FinanceViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = FinanceRepository(DatabaseHelper(application))

    val transactions  = MutableLiveData<List<Transaction>>()
    val totalIncome   = MutableLiveData<Double>()
    val totalExpenses = MutableLiveData<Double>()
    val balance       = MutableLiveData<Double>()
    val goals         = MutableLiveData<List<SavingsGoal>>()
    val currentMonthGoal = MutableLiveData<SavingsGoal?>()

    private var searchQuery = ""

    init { refreshAll() }

    fun refreshAll() = viewModelScope.launch(Dispatchers.IO) {
        val allTx    = repository.getAllTransactions()
        val income   = repository.getTotalIncome()
        val expenses = repository.getTotalExpenses()
        withContext(Dispatchers.Main) {
            transactions.value  = if (searchQuery.isBlank()) allTx
            else repository.searchTransactions(searchQuery)
            totalIncome.value   = income
            totalExpenses.value = expenses
            balance.value       = income - expenses
            goals.value         = repository.getAllGoals()
        }
    }

    fun refreshGoalForMonth(monthYear: String) = viewModelScope.launch(Dispatchers.IO) {
        val goal = repository.getGoalForMonth(monthYear)
        withContext(Dispatchers.Main) { currentMonthGoal.value = goal }
    }

    fun setSearchQuery(query: String) {
        searchQuery = query
        viewModelScope.launch(Dispatchers.IO) {
            val result = if (query.isBlank()) repository.getAllTransactions()
            else repository.searchTransactions(query)
            withContext(Dispatchers.Main) { transactions.value = result }
        }
    }

    fun insertTransaction(t: Transaction) = viewModelScope.launch(Dispatchers.IO) {
        repository.insertTransaction(t); refreshAll()
    }

    fun updateTransaction(t: Transaction) = viewModelScope.launch(Dispatchers.IO) {
        repository.updateTransaction(t); refreshAll()
    }

    fun deleteTransaction(id: Long) = viewModelScope.launch(Dispatchers.IO) {
        repository.deleteTransaction(id); refreshAll()
    }

    fun getSpendingByCategory(): Map<TransactionCategory, Double> {
        val result = mutableMapOf<TransactionCategory, Double>()
        TransactionCategory.values().forEach { cat ->
            val total = repository.getTotalByCategory(cat)
            if (total > 0) result[cat] = total
        }
        return result
    }

    fun insertGoal(g: SavingsGoal) = viewModelScope.launch(Dispatchers.IO) {
        repository.insertGoal(g)
        withContext(Dispatchers.Main) { refreshAll(); refreshGoalForMonth(g.monthYear) }
    }

    fun updateGoal(g: SavingsGoal) = viewModelScope.launch(Dispatchers.IO) {
        repository.updateGoal(g)
        withContext(Dispatchers.Main) { refreshAll(); refreshGoalForMonth(g.monthYear) }
    }

    fun deleteGoal(id: Long, monthYear: String) = viewModelScope.launch(Dispatchers.IO) {
        repository.deleteGoal(id)
        withContext(Dispatchers.Main) { refreshAll(); refreshGoalForMonth(monthYear) }
    }

    fun addToGoal(goal: SavingsGoal, amount: Double) {
        updateGoal(goal.copy(currentAmount = goal.currentAmount + amount))
    }
}