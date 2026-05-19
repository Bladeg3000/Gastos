package com.expense.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.expense.app.database.entity.Expense
import com.expense.app.repository.AppRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AddExpenseViewModel(
    private val repo: AppRepository
) : ViewModel() {

    private val _state = MutableStateFlow(AddExpenseState())
    val state: StateFlow<AddExpenseState> = _state.asStateFlow()

    fun setExpenseType(isExpense: Boolean) {
        _state.value = _state.value.copy(isExpense = isExpense)
    }

    fun setAmount(amount: String) {
        _state.value = _state.value.copy(amount = amount)
    }

    fun setCategory(category: String) {
        _state.value = _state.value.copy(category = category)
    }

    fun setAccountType(accountType: String) {
        _state.value = _state.value.copy(accountType = accountType)
    }

    fun setDate(dateMillis: Long) {
        _state.value = _state.value.copy(dateMillis = dateMillis)
    }

    fun setNote(note: String) {
        _state.value = _state.value.copy(note = note)
    }

    fun loadExpense(id: Long) {
        viewModelScope.launch {
            repo.getExpenseById(id)?.let { expense ->
                _state.value = _state.value.copy(
                    editingId = expense.id,
                    isExpense = expense.isExpense,
                    amount = expense.amount.toString(),
                    category = expense.category,
                    accountType = expense.accountType,
                    dateMillis = expense.dateMillis,
                    note = expense.note,
                    isEditing = true,
                    originalExpense = expense
                )
            }
        }
    }

    fun save(onSaved: () -> Unit) {
        viewModelScope.launch {
            val amountValue = _state.value.amount.toDoubleOrNull() ?: return@launch
            if (_state.value.category.isEmpty()) return@launch

            val expense = Expense(
                id = _state.value.editingId,
                amount = amountValue,
                category = _state.value.category,
                dateMillis = _state.value.dateMillis,
                accountType = _state.value.accountType,
                isExpense = _state.value.isExpense,
                note = _state.value.note
            )

            if (_state.value.isEditing) {
                repo.updateExpense(expense)
            } else {
                repo.insertExpense(expense)
            }
            onSaved()
        }
    }

    fun delete(onDeleted: () -> Unit) {
        viewModelScope.launch {
            val original = _state.value.originalExpense
            if (original != null) {
                repo.deleteExpense(original)
            }
            onDeleted()
        }
    }
}

data class AddExpenseState(
    val editingId: Long = 0,
    val isExpense: Boolean = true,
    val amount: String = "",
    val category: String = "",
    val accountType: String = "PRIMARY",
    val dateMillis: Long = System.currentTimeMillis(),
    val note: String = "",
    val isEditing: Boolean = false,
    val originalExpense: Expense? = null
)
