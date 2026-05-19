package com.expense.app.repository

import com.expense.app.database.dao.AccountBalanceDao
import com.expense.app.database.dao.ExpenseDao
import com.expense.app.database.dao.SettingsDao
import com.expense.app.database.entity.AccountBalance
import com.expense.app.database.entity.Expense
import com.expense.app.database.entity.SettingsEntity
import kotlinx.coroutines.flow.Flow

class AppRepository(
    private val expenseDao: ExpenseDao,
    private val balanceDao: AccountBalanceDao,
    private val settingsDao: SettingsDao
) {

    fun getAllExpenses(): Flow<List<Expense>> = expenseDao.getAllExpenses()

    fun getExpensesBetween(start: Long, end: Long): Flow<List<Expense>> =
        expenseDao.getExpensesBetween(start, end)

    suspend fun getExpensesBetweenList(start: Long, end: Long): List<Expense> =
        expenseDao.getExpensesBetweenList(start, end)

    fun getTotalExpenses(start: Long, end: Long): Flow<Double?> =
        expenseDao.getTotalExpenses(start, end)

    fun getTotalIncome(start: Long, end: Long): Flow<Double?> =
        expenseDao.getTotalIncome(start, end)

    fun getExpensesByCategory(start: Long, end: Long): Flow<List<com.expense.app.database.dao.CategoryTotal>> =
        expenseDao.getExpensesByCategory(start, end)

    fun getTotalExpensesByAccount(account: String): Flow<Double?> =
        expenseDao.getTotalExpensesByAccount(account)

    fun getTotalIncomeByAccount(account: String): Flow<Double?> =
        expenseDao.getTotalIncomeByAccount(account)

    suspend fun insertExpense(expense: Expense) {
        val id = expenseDao.insert(expense)
        updateBalance(expense.accountType, expense.amount, expense.isExpense)
    }

    suspend fun getExpenseById(id: Long): Expense? = expenseDao.getById(id)

    suspend fun updateExpense(expense: Expense) {
        val old = expenseDao.getById(expense.id)
        if (old != null) {
            reverseBalance(old.accountType, old.amount, old.isExpense)
        }
        expenseDao.insert(expense)
        updateBalance(expense.accountType, expense.amount, expense.isExpense)
    }

    suspend fun deleteExpense(expense: Expense) {
        expenseDao.delete(expense)
        reverseBalance(expense.accountType, expense.amount, expense.isExpense)
    }

    suspend fun deleteExpenseById(id: Long, accountType: String, amount: Double, isExpense: Boolean) {
        expenseDao.deleteById(id)
        reverseBalance(accountType, amount, isExpense)
    }

    fun getBalance(accountType: String): Flow<AccountBalance?> =
        balanceDao.getBalance(accountType)

    suspend fun getBalanceOnce(accountType: String): AccountBalance? =
        balanceDao.getBalanceOnce(accountType)

    fun getAllBalances(): Flow<List<AccountBalance>> =
        balanceDao.getAllBalances()

    suspend fun setInitialBalance(accountType: String, balance: Double) {
        balanceDao.setBalance(AccountBalance(accountType, balance))
    }

    private suspend fun updateBalance(accountType: String, amount: Double, isExpense: Boolean) {
        val current = balanceDao.getBalanceOnce(accountType)
        val newBalance = if (current != null) {
            if (isExpense) current.balance - amount else current.balance + amount
        } else {
            if (isExpense) -amount else amount
        }
        balanceDao.setBalance(AccountBalance(accountType, newBalance))
    }

    private suspend fun reverseBalance(accountType: String, amount: Double, wasExpense: Boolean) {
        val current = balanceDao.getBalanceOnce(accountType)
        if (current != null) {
            val newBalance = if (wasExpense) current.balance + amount else current.balance - amount
            balanceDao.setBalance(AccountBalance(accountType, newBalance))
        }
    }

    suspend fun getSetting(key: String): String? =
        settingsDao.getSetting(key)?.value

    fun getSettingFlow(key: String): Flow<SettingsEntity?> =
        settingsDao.getSettingFlow(key)

    suspend fun setSetting(key: String, value: String) {
        settingsDao.setSetting(SettingsEntity(key, value))
    }
}
