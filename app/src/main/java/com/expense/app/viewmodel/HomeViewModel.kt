package com.expense.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.expense.app.database.entity.AccountBalance
import com.expense.app.database.entity.Expense
import com.expense.app.repository.AppRepository
import com.expense.app.util.AppCurrency
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar

class HomeViewModel(
    private val repo: AppRepository
) : ViewModel() {

    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state.asStateFlow()

    init {
        loadData()
    }

    fun loadData() {
        viewModelScope.launch {
            val currencyCode = repo.getSetting("currency") ?: AppCurrency.EUR.code
            val currency = AppCurrency.fromCode(currencyCode)
            val balanceMode = repo.getSetting("balance_mode") ?: "SUM"
            val budgetStr = repo.getSetting("monthly_budget") ?: ""
            val period = repo.getSetting("budget_period") ?: "weekly"

            _state.value = _state.value.copy(
                currency = currency,
                balanceMode = balanceMode,
                monthlyBudget = budgetStr.toDoubleOrNull() ?: 0.0,
                budgetPeriod = period
            )
        }

        viewModelScope.launch {
            repo.getAllBalances().collect { balances ->
                val primary = balances.find { it.accountType == "PRIMARY" }
                val secondary = balances.find { it.accountType == "SECONDARY" }
                _state.value = _state.value.copy(primaryBalance = primary, secondaryBalance = secondary)
            }
        }

        viewModelScope.launch {
            repo.getAllExpenses().collect { expenses ->
                val cal = Calendar.getInstance()
                cal.set(Calendar.HOUR_OF_DAY, 0)
                cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)

                val period = _state.value.budgetPeriod
                val startMillis: Long
                val endMillis: Long

                if (period == "weekly") {
                    cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
                    startMillis = cal.timeInMillis
                    cal.add(Calendar.DAY_OF_WEEK, 6)
                    cal.set(Calendar.HOUR_OF_DAY, 23)
                    cal.set(Calendar.MINUTE, 59)
                    cal.set(Calendar.SECOND, 59)
                    endMillis = cal.timeInMillis
                } else {
                    cal.set(Calendar.DAY_OF_MONTH, 1)
                    startMillis = cal.timeInMillis
                    cal.add(Calendar.MONTH, 1)
                    cal.add(Calendar.DAY_OF_MONTH, -1)
                    cal.set(Calendar.HOUR_OF_DAY, 23)
                    cal.set(Calendar.MINUTE, 59)
                    cal.set(Calendar.SECOND, 59)
                    endMillis = cal.timeInMillis
                }

                val periodExpenses = expenses.filter {
                    it.isExpense && it.dateMillis in startMillis..endMillis
                }
                val totalPeriod = periodExpenses.sumOf { it.amount }

                _state.value = _state.value.copy(
                    recentExpenses = expenses.take(5),
                    allExpenses = expenses,
                    totalExpensesThisPeriod = totalPeriod,
                    periodStart = startMillis,
                    periodEnd = endMillis
                )
            }
        }
    }

    fun computeTotalBalance(): Double {
        val s = _state.value
        val primary = s.primaryBalance?.balance ?: 0.0
        val secondary = s.secondaryBalance?.balance ?: 0.0
        return when (s.balanceMode) {
            "PRIMARY" -> primary
            "SECONDARY" -> secondary
            else -> primary + secondary
        }
    }

    fun isBudgetNearLimit(): Boolean {
        val s = _state.value
        return s.monthlyBudget > 0 && s.totalExpensesThisPeriod >= s.monthlyBudget
    }

    fun budgetRemaining(): Double {
        val s = _state.value
        return if (s.monthlyBudget > 0) s.monthlyBudget - s.totalExpensesThisPeriod else 0.0
    }

    fun budgetPercentage(): Float {
        val s = _state.value
        return if (s.monthlyBudget > 0) (s.totalExpensesThisPeriod / s.monthlyBudget).toFloat() else 0f
    }
}

data class HomeState(
    val primaryBalance: AccountBalance? = null,
    val secondaryBalance: AccountBalance? = null,
    val recentExpenses: List<Expense> = emptyList(),
    val allExpenses: List<Expense> = emptyList(),
    val currency: AppCurrency = AppCurrency.EUR,
    val balanceMode: String = "SUM",
    val monthlyBudget: Double = 0.0,
    val totalExpensesThisPeriod: Double = 0.0,
    val budgetPeriod: String = "weekly",
    val periodStart: Long = 0,
    val periodEnd: Long = 0
)
