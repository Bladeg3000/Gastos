package com.expense.app.viewmodel

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.expense.app.ExpenseApp
import com.expense.app.data.PreferencesManager
import com.expense.app.repository.AppRepository

class AppViewModelFactory(private val app: Application) : ViewModelProvider.Factory {

    private val db = (app as ExpenseApp).database
    private val repo = AppRepository(db.expenseDao(), db.accountBalanceDao(), db.settingsDao())
    private val prefs = PreferencesManager(app)

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(PinViewModel::class.java) -> PinViewModel(prefs, repo)
            modelClass.isAssignableFrom(SetupViewModel::class.java) -> SetupViewModel(repo)
            modelClass.isAssignableFrom(HomeViewModel::class.java) -> HomeViewModel(repo)
            modelClass.isAssignableFrom(AddExpenseViewModel::class.java) -> AddExpenseViewModel(repo)
            modelClass.isAssignableFrom(SettingsViewModel::class.java) -> SettingsViewModel(prefs, repo)
            modelClass.isAssignableFrom(StatisticsViewModel::class.java) -> StatisticsViewModel(repo)
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        } as T
    }
}
