package com.expense.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.expense.app.repository.AppRepository
import com.expense.app.util.AppCurrency
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SetupViewModel(
    private val repo: AppRepository
) : ViewModel() {

    private val _state = MutableStateFlow(SetupState())
    val state: StateFlow<SetupState> = _state.asStateFlow()

    fun setBalanceMode(mode: String) {
        _state.value = _state.value.copy(balanceMode = mode)
    }

    fun setPrimaryBalance(balance: String) {
        _state.value = _state.value.copy(primaryBalance = balance)
    }

    fun setSecondaryBalance(balance: String) {
        _state.value = _state.value.copy(secondaryBalance = balance)
    }

    fun saveConfig() {
        viewModelScope.launch {
            repo.setSetting("language", "es")
            repo.setSetting("balance_mode", _state.value.balanceMode)
            repo.setSetting("currency", AppCurrency.EUR.code)

            val primary = _state.value.primaryBalance.toDoubleOrNull() ?: 0.0
            val secondary = _state.value.secondaryBalance.toDoubleOrNull() ?: 0.0
            repo.setInitialBalance("PRIMARY", primary)
            repo.setInitialBalance("SECONDARY", secondary)

            repo.setSetting("setup_completed", "true")
        }
    }
}

data class SetupState(
    val balanceMode: String = "SUM",
    val primaryBalance: String = "",
    val secondaryBalance: String = ""
)
