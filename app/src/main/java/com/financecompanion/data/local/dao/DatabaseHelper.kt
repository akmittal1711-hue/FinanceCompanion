package com.financecompanion.data.local.dao

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.financecompanion.data.local.entity.SavingsGoal
import com.financecompanion.data.local.entity.Transaction
import com.financecompanion.data.local.entity.TransactionCategory
import com.financecompanion.data.local.entity.TransactionType

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        const val DATABASE_NAME = "finance_companion.db"
        const val DATABASE_VERSION = 1

        // Transactions table
        const val TABLE_TRANSACTIONS = "transactions"
        const val COL_ID = "id"
        const val COL_AMOUNT = "amount"
        const val COL_TYPE = "type"
        const val COL_CATEGORY = "category"
        const val COL_NOTE = "note"
        const val COL_DATE = "date"

        // Savings Goals table
        const val TABLE_GOALS = "savings_goals"
        const val COL_GOAL_ID = "id"
        const val COL_GOAL_TITLE = "title"
        const val COL_GOAL_TARGET = "target_amount"
        const val COL_GOAL_CURRENT = "current_amount"
        const val COL_GOAL_MONTH_YEAR = "month_year"
        const val COL_GOAL_CREATED = "created_at"
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE $TABLE_TRANSACTIONS (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_AMOUNT REAL NOT NULL,
                $COL_TYPE TEXT NOT NULL,
                $COL_CATEGORY TEXT NOT NULL,
                $COL_NOTE TEXT DEFAULT '',
                $COL_DATE INTEGER NOT NULL
            )
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE $TABLE_GOALS (
                $COL_GOAL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_GOAL_TITLE TEXT NOT NULL,
                $COL_GOAL_TARGET REAL NOT NULL,
                $COL_GOAL_CURRENT REAL DEFAULT 0.0,
                $COL_GOAL_MONTH_YEAR TEXT NOT NULL,
                $COL_GOAL_CREATED INTEGER NOT NULL
            )
        """.trimIndent())
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_TRANSACTIONS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_GOALS")
        onCreate(db)
    }

    // ── TRANSACTIONS ──────────────────────────────────────────────────────────

    fun insertTransaction(t: Transaction): Long {
        val cv = ContentValues().apply {
            put(COL_AMOUNT, t.amount)
            put(COL_TYPE, t.type.name)
            put(COL_CATEGORY, t.category.name)
            put(COL_NOTE, t.note)
            put(COL_DATE, t.date)
        }
        return writableDatabase.insert(TABLE_TRANSACTIONS, null, cv)
    }

    fun updateTransaction(t: Transaction): Int {
        val cv = ContentValues().apply {
            put(COL_AMOUNT, t.amount)
            put(COL_TYPE, t.type.name)
            put(COL_CATEGORY, t.category.name)
            put(COL_NOTE, t.note)
            put(COL_DATE, t.date)
        }
        return writableDatabase.update(
            TABLE_TRANSACTIONS, cv,
            "$COL_ID = ?", arrayOf(t.id.toString())
        )
    }

    fun deleteTransaction(id: Long): Int =
        writableDatabase.delete(TABLE_TRANSACTIONS, "$COL_ID = ?", arrayOf(id.toString()))

    fun getAllTransactions(): List<Transaction> {
        val list = mutableListOf<Transaction>()
        val cursor = readableDatabase.query(
            TABLE_TRANSACTIONS, null, null, null, null, null, "$COL_DATE DESC"
        )
        cursor.use { while (it.moveToNext()) list.add(cursorToTransaction(it)) }
        return list
    }

    fun getTransactionById(id: Long): Transaction? {
        val cursor = readableDatabase.query(
            TABLE_TRANSACTIONS, null,
            "$COL_ID = ?", arrayOf(id.toString()),
            null, null, null
        )
        return cursor.use { if (it.moveToFirst()) cursorToTransaction(it) else null }
    }

    fun searchTransactions(query: String): List<Transaction> {
        val list = mutableListOf<Transaction>()
        val cursor = readableDatabase.query(
            TABLE_TRANSACTIONS, null,
            "$COL_NOTE LIKE ?", arrayOf("%$query%"),
            null, null, "$COL_DATE DESC"
        )
        cursor.use { while (it.moveToNext()) list.add(cursorToTransaction(it)) }
        return list
    }

    fun getTotalByType(type: TransactionType): Double {
        val cursor = readableDatabase.rawQuery(
            "SELECT SUM($COL_AMOUNT) FROM $TABLE_TRANSACTIONS WHERE $COL_TYPE = ?",
            arrayOf(type.name)
        )
        return cursor.use { if (it.moveToFirst()) it.getDouble(0) else 0.0 }
    }

    fun getTotalByCategory(category: TransactionCategory): Double {
        val cursor = readableDatabase.rawQuery(
            "SELECT SUM($COL_AMOUNT) FROM $TABLE_TRANSACTIONS WHERE $COL_CATEGORY = ? AND $COL_TYPE = 'EXPENSE'",
            arrayOf(category.name)
        )
        return cursor.use { if (it.moveToFirst()) it.getDouble(0) else 0.0 }
    }

    fun getTransactionsByDateRange(startDate: Long, endDate: Long): List<Transaction> {
        val list = mutableListOf<Transaction>()
        val cursor = readableDatabase.query(
            TABLE_TRANSACTIONS, null,
            "$COL_DATE BETWEEN ? AND ?",
            arrayOf(startDate.toString(), endDate.toString()),
            null, null, "$COL_DATE DESC"
        )
        cursor.use { while (it.moveToNext()) list.add(cursorToTransaction(it)) }
        return list
    }

    private fun cursorToTransaction(cursor: Cursor) = Transaction(
        id       = cursor.getLong(cursor.getColumnIndexOrThrow(COL_ID)),
        amount   = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_AMOUNT)),
        type     = TransactionType.valueOf(cursor.getString(cursor.getColumnIndexOrThrow(COL_TYPE))),
        category = TransactionCategory.valueOf(cursor.getString(cursor.getColumnIndexOrThrow(COL_CATEGORY))),
        note     = cursor.getString(cursor.getColumnIndexOrThrow(COL_NOTE)),
        date     = cursor.getLong(cursor.getColumnIndexOrThrow(COL_DATE))
    )

    // ── SAVINGS GOALS ─────────────────────────────────────────────────────────

    fun insertGoal(g: SavingsGoal): Long {
        val cv = ContentValues().apply {
            put(COL_GOAL_TITLE, g.title)
            put(COL_GOAL_TARGET, g.targetAmount)
            put(COL_GOAL_CURRENT, g.currentAmount)
            put(COL_GOAL_MONTH_YEAR, g.monthYear)
            put(COL_GOAL_CREATED, g.createdAt)
        }
        return writableDatabase.insert(TABLE_GOALS, null, cv)
    }

    fun updateGoal(g: SavingsGoal): Int {
        val cv = ContentValues().apply {
            put(COL_GOAL_TITLE, g.title)
            put(COL_GOAL_TARGET, g.targetAmount)
            put(COL_GOAL_CURRENT, g.currentAmount)
            put(COL_GOAL_MONTH_YEAR, g.monthYear)
        }
        return writableDatabase.update(
            TABLE_GOALS, cv,
            "$COL_GOAL_ID = ?", arrayOf(g.id.toString())
        )
    }

    fun deleteGoal(id: Long): Int =
        writableDatabase.delete(TABLE_GOALS, "$COL_GOAL_ID = ?", arrayOf(id.toString()))

    fun getAllGoals(): List<SavingsGoal> {
        val list = mutableListOf<SavingsGoal>()
        val cursor = readableDatabase.query(
            TABLE_GOALS, null, null, null, null, null, "$COL_GOAL_CREATED DESC"
        )
        cursor.use { while (it.moveToNext()) list.add(cursorToGoal(it)) }
        return list
    }

    fun getGoalForMonth(monthYear: String): SavingsGoal? {
        val cursor = readableDatabase.query(
            TABLE_GOALS, null,
            "$COL_GOAL_MONTH_YEAR = ?", arrayOf(monthYear),
            null, null, null, "1"
        )
        return cursor.use { if (it.moveToFirst()) cursorToGoal(it) else null }
    }

    private fun cursorToGoal(cursor: Cursor) = SavingsGoal(
        id            = cursor.getLong(cursor.getColumnIndexOrThrow(COL_GOAL_ID)),
        title         = cursor.getString(cursor.getColumnIndexOrThrow(COL_GOAL_TITLE)),
        targetAmount  = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_GOAL_TARGET)),
        currentAmount = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_GOAL_CURRENT)),
        monthYear     = cursor.getString(cursor.getColumnIndexOrThrow(COL_GOAL_MONTH_YEAR)),
        createdAt     = cursor.getLong(cursor.getColumnIndexOrThrow(COL_GOAL_CREATED))
    )
}