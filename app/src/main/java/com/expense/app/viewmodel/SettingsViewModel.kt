package com.expense.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.expense.app.data.PreferencesManager
import com.expense.app.repository.AppRepository
import com.expense.app.util.AppCurrency
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.security.MessageDigest

class SettingsViewModel(
    private val prefs: PreferencesManager,
    private val repo: AppRepository
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsState())
    val state: StateFlow<SettingsState> = _state.asStateFlow()

    init {
        loadSettings()
    }

    private fun loadSettings() {
        viewModelScope.launch {
            val currency = repo.getSetting("currency") ?: AppCurrency.EUR.code
            val balanceMode = repo.getSetting("balance_mode") ?: "SUM"
            val primary = repo.getBalanceOnce("PRIMARY")?.balance ?: 0.0
            val secondary = repo.getBalanceOnce("SECONDARY")?.balance ?: 0.0
            val budget = repo.getSetting("monthly_budget") ?: ""
            val period = repo.getSetting("budget_period") ?: "weekly"

            _state.value = _state.value.copy(
                selectedCurrency = currency,
                balanceMode = balanceMode,
                primaryBalance = primary.toString(),
                secondaryBalance = secondary.toString(),
                monthlyBudget = budget,
                budgetPeriod = period
            )
        }
    }

    fun setCurrency(currency: String) {
        _state.value = _state.value.copy(selectedCurrency = currency)
    }

    fun saveCurrency() {
        viewModelScope.launch {
            repo.setSetting("currency", _state.value.selectedCurrency)
        }
    }

    fun setMonthlyBudget(budget: String) {
        _state.value = _state.value.copy(monthlyBudget = budget)
    }

    fun setBudgetPeriod(period: String) {
        _state.value = _state.value.copy(budgetPeriod = period)
    }

    fun saveMonthlyBudget() {
        viewModelScope.launch {
            repo.setSetting("monthly_budget", _state.value.monthlyBudget)
            repo.setSetting("budget_period", _state.value.budgetPeriod)
        }
    }

    fun setBalanceMode(mode: String) {
        _state.value = _state.value.copy(balanceMode = mode)
    }

    fun setPrimaryBalance(balance: String) {
        _state.value = _state.value.copy(primaryBalance = balance)
    }

    fun setSecondaryBalance(balance: String) {
        _state.value = _state.value.copy(secondaryBalance = balance)
    }

    fun saveBalances() {
        viewModelScope.launch {
            repo.setSetting("balance_mode", _state.value.balanceMode)
            val primary = _state.value.primaryBalance.toDoubleOrNull() ?: 0.0
            val secondary = _state.value.secondaryBalance.toDoubleOrNull() ?: 0.0
            repo.setInitialBalance("PRIMARY", primary)
            repo.setInitialBalance("SECONDARY", secondary)
        }
    }

    fun changePin(oldPin: String, newPin: String, confirmPin: String): Boolean {
        if (newPin != confirmPin) {
            _state.value = _state.value.copy(pinError = "Los PIN no coinciden")
            return false
        }
        if (newPin.length != 4) {
            _state.value = _state.value.copy(pinError = "El PIN debe tener 4 d\u00EDgitos")
            return false
        }
        val storedHash = prefs.getPinHash()
        if (storedHash != null && hashPin(oldPin) != storedHash) {
            _state.value = _state.value.copy(pinError = "PIN actual incorrecto")
            return false
        }
        prefs.savePinHash(hashPin(newPin))
        _state.value = _state.value.copy(
            oldPin = "", newPin = "", confirmPin = "", pinError = null, pinSuccess = true
        )
        return true
    }

    fun setOldPin(pin: String) { _state.value = _state.value.copy(oldPin = pin) }
    fun setNewPin(pin: String) { _state.value = _state.value.copy(newPin = pin) }
    fun setConfirmPin(pin: String) { _state.value = _state.value.copy(confirmPin = pin) }

    private fun hashPin(pin: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(pin.toByteArray())
        return hash.joinToString("") { "%02x".format(it) }
    }
}

data class SettingsState(
    val selectedCurrency: String = AppCurrency.EUR.code,
    val balanceMode: String = "SUM",
    val primaryBalance: String = "",
    val secondaryBalance: String = "",
    val monthlyBudget: String = "",
    val budgetPeriod: String = "weekly",
    val oldPin: String = "",
    val newPin: String = "",
    val confirmPin: String = "",
    val pinError: String? = null,
    val pinSuccess: Boolean = false
)
