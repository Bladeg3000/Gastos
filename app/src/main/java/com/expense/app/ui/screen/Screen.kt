package com.expense.app.ui.screen

sealed class Screen(val route: String) {
    object Pin : Screen("pin")
    object ChangePin : Screen("change_pin")
    object BalanceConfig : Screen("balance_config")
    object Home : Screen("home")
    object AddExpense : Screen("add_expense")
    object EditExpense : Screen("edit_expense/{id}") {
        fun createRoute(id: Long) = "edit_expense/$id"
    }
    object Report : Screen("report")
}
