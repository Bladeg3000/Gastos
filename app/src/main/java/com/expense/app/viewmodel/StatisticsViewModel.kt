package com.expense.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.expense.app.database.dao.CategoryTotal
import com.expense.app.repository.AppRepository
import com.expense.app.util.AppCurrency
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar

class StatisticsViewModel(
    private val repo: AppRepository
) : ViewModel() {

    private val _state = MutableStateFlow(StatisticsState())
    val state: StateFlow<StatisticsState> = _state.asStateFlow()

    init {
        loadStats()
    }

    fun loadStats() {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        val startOfMonth = cal.timeInMillis
        cal.add(Calendar.MONTH, 1)
        val endOfMonth = cal.timeInMillis - 1

        _state.value = _state.value.copy(
            selectedStartMillis = startOfMonth,
            selectedEndMillis = endOfMonth
        )

        viewModelScope.launch {
            val currencyCode = repo.getSetting("currency") ?: AppCurrency.EUR.code
            _state.value = _state.value.copy(currency = AppCurrency.fromCode(currencyCode))
        }

        viewModelScope.launch {
            repo.getExpensesByCategory(startOfMonth, endOfMonth).collect { categories ->
                _state.value = _state.value.copy(categoryTotals = categories)
            }
        }

        viewModelScope.launch {
            repo.getTotalExpenses(startOfMonth, endOfMonth).collect { total ->
                _state.value = _state.value.copy(totalExpenses = total ?: 0.0)
            }
        }

        viewModelScope.launch {
            repo.getTotalIncome(startOfMonth, endOfMonth).collect { total ->
                _state.value = _state.value.copy(totalIncome = total ?: 0.0)
            }
        }

        loadMonthlyData()
    }

    private fun loadMonthlyData() {
        viewModelScope.launch {
            val monthlyData = mutableListOf<Pair<String, Double>>()
            val cal = Calendar.getInstance()

            for (i in 5 downTo 0) {
                cal.timeInMillis = System.currentTimeMillis()
                cal.add(Calendar.MONTH, -i)
                cal.set(Calendar.DAY_OF_MONTH, 1)
                cal.set(Calendar.HOUR_OF_DAY, 0)
                cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)
                val start = cal.timeInMillis
                val startMonth = cal.get(Calendar.MONTH)
                cal.add(Calendar.MONTH, 1)
                val end = cal.timeInMillis - 1

                val monthLabel = when (startMonth) {
                    0 -> "Jan"; 1 -> "Feb"; 2 -> "Mar"; 3 -> "Apr"
                    4 -> "May"; 5 -> "Jun"; 6 -> "Jul"; 7 -> "Aug"
                    8 -> "Sep"; 9 -> "Oct"; 10 -> "Nov"; 11 -> "Dec"
                    else -> ""
                }

                val expenses = repo.getExpensesBetweenList(start, end)
                val total = expenses.filter { it.isExpense }.sumOf { it.amount }
                monthlyData.add(monthLabel to total)
            }

            _state.value = _state.value.copy(monthlyTotals = monthlyData)
        }
    }
}

data class StatisticsState(
    val categoryTotals: List<CategoryTotal> = emptyList(),
    val totalExpenses: Double = 0.0,
    val totalIncome: Double = 0.0,
    val selectedStartMillis: Long = 0,
    val selectedEndMillis: Long = 0,
    val currency: AppCurrency = AppCurrency.EUR,
    val monthlyTotals: List<Pair<String, Double>> = emptyList()
)
