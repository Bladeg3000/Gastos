package com.expense.app

import android.app.Application
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.expense.app.theme.AppTheme
import com.expense.app.ui.screen.AddExpenseScreen
import com.expense.app.ui.screen.BalanceConfigScreen
import com.expense.app.ui.screen.ChangePinScreen
import com.expense.app.ui.screen.HomeScreen
import com.expense.app.ui.screen.PinScreen
import com.expense.app.ui.screen.ReportScreen
import com.expense.app.ui.screen.Screen
import com.expense.app.viewmodel.AddExpenseViewModel
import com.expense.app.viewmodel.AppViewModelFactory
import com.expense.app.viewmodel.HomeViewModel
import com.expense.app.viewmodel.PinViewModel
import com.expense.app.viewmodel.SetupViewModel
import com.expense.app.viewmodel.SettingsViewModel
import com.expense.app.viewmodel.StatisticsViewModel

@Composable
fun AppContent() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val app = context.applicationContext as Application
    val factory = remember { AppViewModelFactory(app) }

    AppTheme {
        NavHost(
            navController = navController,
            startDestination = Screen.Pin.route
        ) {
            composable(Screen.Pin.route) {
                val vm: PinViewModel = viewModel(factory = factory)
                PinScreen(
                    onPinSuccess = { setupCompleted ->
                        val isDefaultPin = vm.state.value.isDefaultPin
                        if (isDefaultPin) {
                            navController.navigate(Screen.ChangePin.route) {
                                popUpTo(Screen.Pin.route) { inclusive = true }
                            }
                        } else if (setupCompleted) {
                            navController.navigate(Screen.Home.route) {
                                popUpTo(Screen.Pin.route) { inclusive = true }
                            }
                        } else {
                            navController.navigate(Screen.BalanceConfig.route) {
                                popUpTo(Screen.Pin.route) { inclusive = true }
                            }
                        }
                    },
                    viewModel = vm
                )
            }

            composable(Screen.ChangePin.route) {
                val vm: PinViewModel = viewModel(factory = factory)
                ChangePinScreen(
                    onPinChanged = {
                        navController.navigate(Screen.BalanceConfig.route) {
                            popUpTo(Screen.ChangePin.route) { inclusive = true }
                        }
                    },
                    viewModel = vm
                )
            }

            composable(Screen.BalanceConfig.route) {
                val vm: SetupViewModel = viewModel(factory = factory)
                BalanceConfigScreen(
                    onComplete = {
                        vm.saveConfig()
                        navController.navigate(Screen.Home.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                    viewModel = vm
                )
            }

            composable(Screen.Home.route) {
                val homeVM: HomeViewModel = viewModel(factory = factory)
                val addVM: AddExpenseViewModel = viewModel(factory = factory)
                val statsVM: StatisticsViewModel = viewModel(factory = factory)
                val settingsVM: SettingsViewModel = viewModel(factory = factory)

                HomeScreen(
                    onAddExpense = { id ->
                        if (id != null) {
                            navController.navigate(Screen.EditExpense.createRoute(id))
                        } else {
                            navController.navigate(Screen.AddExpense.route)
                        }
                    },
                    onReport = {
                        navController.navigate(Screen.Report.route)
                    },
                    onRestart = {
                        (context as? android.app.Activity)?.recreate()
                    },
                    onExit = {
                        (context as? android.app.Activity)?.finishAffinity()
                    },
                    homeViewModel = homeVM,
                    addExpenseViewModel = addVM,
                    statsViewModel = statsVM,
                    settingsViewModel = settingsVM
                )
            }

            composable(Screen.AddExpense.route) {
                val vm: AddExpenseViewModel = viewModel(factory = factory)
                AddExpenseScreen(
                    expenseId = null,
                    onBack = { navController.popBackStack() },
                    viewModel = vm
                )
            }

            composable(
                route = Screen.EditExpense.route,
                arguments = listOf(navArgument("id") { type = NavType.LongType })
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getLong("id") ?: 0L
                val vm: AddExpenseViewModel = viewModel(factory = factory)
                AddExpenseScreen(
                    expenseId = id,
                    onBack = { navController.popBackStack() },
                    viewModel = vm
                )
            }

            composable(Screen.Report.route) {
                val homeVM: HomeViewModel = viewModel(factory = factory)
                val state = homeVM.state.collectAsState()
                val db = (app as ExpenseApp).database

                ReportScreen(
                    onBack = { navController.popBackStack() },
                    currency = state.value.currency,
                    onGetExpenses = {
                        db.expenseDao().getExpensesBetweenList(0, System.currentTimeMillis())
                    }
                )
            }
        }
    }
}
