package com.expense.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.expense.app.data.PreferencesManager
import com.expense.app.repository.AppRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.security.MessageDigest

class PinViewModel(
    private val prefs: PreferencesManager,
    private val repo: AppRepository
) : ViewModel() {

    private val _state = MutableStateFlow(PinState())
    val state: StateFlow<PinState> = _state.asStateFlow()

    init {
        _state.value = _state.value.copy(isPinSet = prefs.isPinSet())
    }

    fun onDigit(digit: String) {
        val current = _state.value.enteredPin
        if (current.length < 4) {
            _state.value = _state.value.copy(enteredPin = current + digit, error = null)
        }
        if (current.length == 3) {
            verifyPin()
        }
    }

    fun onDelete() {
        val current = _state.value.enteredPin
        if (current.isNotEmpty()) {
            _state.value = _state.value.copy(enteredPin = current.dropLast(1), error = null)
        }
    }

    fun verifyPin() {
        val entered = _state.value.enteredPin
        if (_state.value.isPinSet) {
            val storedHash = prefs.getPinHash()
            if (storedHash != null && hashPin(entered) == storedHash) {
                viewModelScope.launch {
                    val setupCompleted = repo.getSetting("setup_completed") == "true"
                    _state.value = _state.value.copy(pinVerified = true, setupCompleted = setupCompleted, error = null)
                }
            } else {
                _state.value = _state.value.copy(error = "Invalid PIN", enteredPin = "")
            }
        } else {
            if (entered == "1234") {
                _state.value = _state.value.copy(pinVerified = true, isDefaultPin = true, error = null)
            } else {
                _state.value = _state.value.copy(error = "Invalid PIN", enteredPin = "")
            }
        }
    }

    fun saveNewPin(newPin: String) {
        prefs.savePinHash(hashPin(newPin))
        _state.value = _state.value.copy(pinChanged = true)
    }

    private fun hashPin(pin: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(pin.toByteArray())
        return hash.joinToString("") { "%02x".format(it) }
    }
}

data class PinState(
    val enteredPin: String = "",
    val error: String? = null,
    val isPinSet: Boolean = false,
    val pinVerified: Boolean = false,
    val isDefaultPin: Boolean = false,
    val pinChanged: Boolean = false,
    val setupCompleted: Boolean = false
)
