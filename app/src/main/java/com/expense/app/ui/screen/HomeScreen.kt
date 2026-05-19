package com.expense.app.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.expense.app.database.entity.Expense
import com.expense.app.ui.components.BarData
import com.expense.app.ui.components.DonutChart
import com.expense.app.ui.components.PieSlice
import com.expense.app.ui.components.SimpleBarChart
import com.expense.app.ui.components.getCategoryDisplayName
import com.expense.app.util.AppCurrency
import com.expense.app.viewmodel.AddExpenseViewModel
import com.expense.app.viewmodel.HomeViewModel
import com.expense.app.viewmodel.SettingsViewModel
import com.expense.app.viewmodel.StatisticsViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

val chartColors = listOf(
    Color(0xFF6750A4), Color(0xFFB3261E), Color(0xFF2196F3),
    Color(0xFF4CAF50), Color(0xFFFF9800), Color(0xFF9C27B0),
    Color(0xFF00BCD4), Color(0xFF795548), Color(0xFF607D8B),
    Color(0xFFE91E63), Color(0xFFCDDC39), Color(0xFFFF5722)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onAddExpense: (Long?) -> Unit,
    onReport: () -> Unit,
    onRestart: () -> Unit,
    onExit: () -> Unit,
    homeViewModel: HomeViewModel,
    addExpenseViewModel: AddExpenseViewModel,
    statsViewModel: StatisticsViewModel,
    settingsViewModel: SettingsViewModel
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            when (selectedTab) {
                                0 -> "Control de Gastos"
                                1 -> "Gastos"
                                2 -> "Estad\u00EDsticas"
                                3 -> "Configuraci\u00F3n"
                                else -> ""
                            },
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                        Text(
                            text = "Dise\u00F1ado por WJGB  Espa\u00F1a  2026",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f)
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        bottomBar = {
            NavigationBar(modifier = Modifier.height(56.dp)) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Filled.Home, contentDescription = null) },
                    label = { Text("Home") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Filled.List, contentDescription = null) },
                    label = { Text("Gastos") }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Filled.ShowChart, contentDescription = null) },
                    label = { Text("Stats") }
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Filled.Settings, contentDescription = null) },
                    label = { Text("Ajustes") }
                )
            }
        },
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when (selectedTab) {
                0 -> HomeTabContent(homeViewModel)
                1 -> ExpensesTabContent(homeViewModel, onEdit = { onAddExpense(it) })
                2 -> StatsTabContent(statsViewModel)
                3 -> SettingsTabContent(settingsViewModel, onReport = onReport, onRestart = onRestart)
            }
            if (selectedTab == 0 || selectedTab == 1) {
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.9f))
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = { onAddExpense(null) },
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Icon(
                            Icons.Filled.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text("Nuevo", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    TextButton(
                        onClick = onExit,
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Icon(
                            Icons.Filled.ExitToApp,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text("Salir", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeTabContent(viewModel: HomeViewModel) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) { viewModel.loadData() }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            val total = viewModel.computeTotalBalance()
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "Saldo Total",
                        color = MaterialTheme.colorScheme.onPrimary,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        state.currency.format(total),
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        when (state.balanceMode) {
                            "PRIMARY" -> "Solo cuenta principal"
                            "SECONDARY" -> "Solo cuenta secundaria"
                            else -> "Suma de ambas cuentas"
                        },
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        if (state.monthlyBudget > 0) {
            item {
                val remaining = viewModel.budgetRemaining()
                val percentage = viewModel.budgetPercentage()
                val within5 = remaining in 0.0..5.0
                val exceeded = remaining < 0

                val bgColor = when {
                    exceeded -> Color(0xFFE53935).copy(alpha = 0.15f)
                    within5 -> Color(0xFFFF9800).copy(alpha = 0.15f)
                    else -> MaterialTheme.colorScheme.primaryContainer
                }
                val textColor = when {
                    exceeded -> Color(0xFFE53935)
                    within5 -> Color(0xFFFF9800)
                    else -> MaterialTheme.colorScheme.onPrimaryContainer
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = bgColor)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val periodLabel = if (state.budgetPeriod == "weekly") "semanal" else "mensual"
                            Text("Presupuesto $periodLabel", fontWeight = FontWeight.Bold)
                            Text(
                                when {
                                    exceeded -> "Excedido"
                                    within5 -> "\u00a1Aviso!"
                                    else -> ""
                                },
                                color = textColor,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        val df = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }
                        val rangeText = if (state.budgetPeriod == "weekly") {
                            "Semana del ${df.format(Date(state.periodStart))} al ${df.format(Date(state.periodEnd))}"
                        } else {
                            df.format(Date(state.periodStart)).take(7) // show month/year
                        }
                        Text(
                            rangeText,
                            style = MaterialTheme.typography.bodySmall,
                            color = textColor.copy(alpha = 0.6f)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Gastado: ${state.currency.format(state.totalExpensesThisPeriod)} de ${state.currency.format(state.monthlyBudget)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = textColor.copy(alpha = 0.8f)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { percentage.coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth(),
                            color = textColor,
                            trackColor = textColor.copy(alpha = 0.2f)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            if (exceeded) "Te has pasado en ${state.currency.format(-remaining)}"
                            else "Restan ${state.currency.format(remaining)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = textColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val primaryBalance = state.primaryBalance?.balance ?: 0.0
                val secondaryBalance = state.secondaryBalance?.balance ?: 0.0

                AccountCard(
                    modifier = Modifier.weight(1f),
                    title = "Principal",
                    amount = state.currency.format(primaryBalance),
                    icon = Icons.Filled.Home,
                    color = Color(0xFF4CAF50)
                )
                AccountCard(
                    modifier = Modifier.weight(1f),
                    title = "Secundaria",
                    amount = state.currency.format(secondaryBalance),
                    icon = Icons.Filled.ShoppingCart,
                    color = Color(0xFF2196F3)
                )
            }
        }

        item {
            Text(
                "\u00DAltimos movimientos",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        if (state.recentExpenses.isEmpty()) {
            item {
                Text(
                    "No hay gastos registrados a\u00FAn",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                )
            }
        }

        items(state.recentExpenses) { expense ->
            ExpenseItem(expense = expense, currency = state.currency, onClick = {})
        }
    }
}

@Composable
private fun AccountCard(
    modifier: Modifier,
    title: String,
    amount: String,
    icon: ImageVector,
    color: Color
) {
    Card(modifier = modifier, shape = RoundedCornerShape(12.dp)) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(32.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(title, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
            Text(amount, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}

@Composable
private fun ExpensesTabContent(
    viewModel: HomeViewModel,
    onEdit: (Long) -> Unit
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) { viewModel.loadData() }

    if (state.allExpenses.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                "No hay gastos registrados",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(state.allExpenses) { expense ->
                ExpenseItem(
                    expense = expense,
                    currency = state.currency,
                    onClick = { onEdit(expense.id) }
                )
            }
        }
    }
}

@Composable
private fun ExpenseItem(
    expense: Expense,
    currency: AppCurrency,
    onClick: () -> Unit
) {
    val dateFormat = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (expense.isExpense) Icons.Filled.TrendingDown else Icons.Filled.TrendingUp,
                contentDescription = null,
                tint = if (expense.isExpense) Color(0xFFE53935) else Color(0xFF43A047),
                modifier = Modifier.size(40.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(getCategoryDisplayName(expense.category), fontWeight = FontWeight.Bold)
                Text(
                    dateFormat.format(Date(expense.dateMillis)),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (expense.note.isNotEmpty()) {
                    Text(
                        expense.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Text(
                (if (expense.isExpense) "- " else "+ ") + currency.format(expense.amount),
                fontWeight = FontWeight.Bold,
                color = if (expense.isExpense) Color(0xFFE53935) else Color(0xFF43A047)
            )
        }
    }
}

@Composable
private fun StatsTabContent(viewModel: StatisticsViewModel) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) { viewModel.loadStats() }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatCard(
                    title = "Total Gastado",
                    value = state.currency.format(state.totalExpenses),
                    color = Color(0xFFE53935)
                )
                StatCard(
                    title = "Total Ingresos",
                    value = state.currency.format(state.totalIncome),
                    color = Color(0xFF43A047)
                )
            }
        }

        item {
            Text(
                "Gastos por Categor\u00EDa",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )
            val slices = state.categoryTotals.mapIndexed { index, ct ->
                PieSlice(
                    label = getCategoryDisplayName(ct.category),
                    value = ct.total.toFloat(),
                    color = chartColors[index % chartColors.size]
                )
            }
            DonutChart(slices = slices, modifier = Modifier.padding(top = 8.dp))
        }

        item {
            Text(
                "Resumen Mensual",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )
            val barData = state.monthlyTotals.map { (label, value) ->
                BarData(label = label, value = value.toFloat())
            }
            SimpleBarChart(data = barData)
        }
    }
}

@Composable
private fun StatCard(title: String, value: String, color: Color) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(title, style = MaterialTheme.typography.bodySmall, color = color)
            Text(value, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = color)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsTabContent(
    viewModel: SettingsViewModel,
    onReport: () -> Unit,
    onRestart: () -> Unit
) {
    val state by viewModel.state.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                "Moneda",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (cur in listOf("USD", "EUR", "ARS")) {
                    FilterChip(
                        selected = state.selectedCurrency == cur,
                        onClick = {
                            viewModel.setCurrency(cur)
                            viewModel.saveCurrency()
                        },
                        label = {
                            Text(
                                when (cur) {
                                    "USD" -> "USD ($)"
                                    "EUR" -> "EUR (\u20AC)"
                                    "ARS" -> "ARS ($)"
                                    else -> cur
                                }
                            )
                        }
                    )
                }
            }
        }

        item {
            Text(
                "Modo de Saldo",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val modes = listOf(
                    Triple("SUM", "Sumar", ""),
                    Triple("PRIMARY", "Principal", ""),
                    Triple("SECONDARY", "Secundaria", "")
                )
                for (mode in modes) {
                    FilterChip(
                        selected = state.balanceMode == mode.first,
                        onClick = { viewModel.setBalanceMode(mode.first) },
                        label = { Text(mode.second) }
                    )
                }
            }
        }

        item {
            Text(
                "Presupuesto",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = state.budgetPeriod == "weekly",
                    onClick = { viewModel.setBudgetPeriod("weekly") },
                    label = { Text("Semanal") }
                )
                FilterChip(
                    selected = state.budgetPeriod == "monthly",
                    onClick = { viewModel.setBudgetPeriod("monthly") },
                    label = { Text("Mensual") }
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = state.monthlyBudget,
                onValueChange = viewModel::setMonthlyBudget,
                label = { Text("L\u00EDmite (0 = desactivado)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                prefix = { Text("\u20AC") }
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = { viewModel.saveMonthlyBudget() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Guardar Presupuesto")
            }
        }

        item {
            Text(
                "Saldos Iniciales",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )

            OutlinedTextField(
                value = state.primaryBalance,
                onValueChange = viewModel::setPrimaryBalance,
                label = { Text("Cuenta Principal") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                prefix = { Text("$") }
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = state.secondaryBalance,
                onValueChange = viewModel::setSecondaryBalance,
                label = { Text("Cuenta Secundaria") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                prefix = { Text("$") }
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = { viewModel.saveBalances() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Actualizar Saldos")
            }
        }

        item {
            Text(
                "Cambiar PIN",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )

            OutlinedTextField(
                value = state.oldPin,
                onValueChange = viewModel::setOldPin,
                label = { Text("PIN Actual") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                modifier = Modifier.fillMaxWidth(),
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = state.newPin,
                onValueChange = viewModel::setNewPin,
                label = { Text("Nuevo PIN") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                modifier = Modifier.fillMaxWidth(),
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = state.confirmPin,
                onValueChange = viewModel::setConfirmPin,
                label = { Text("Confirmar PIN") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                modifier = Modifier.fillMaxWidth(),
                maxLines = 1
            )
            val pinError = state.pinError
            if (pinError != null) {
                Text(pinError, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            if (state.pinSuccess) {
                Text(
                    "PIN actualizado",
                    color = Color(0xFF43A047),
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = {
                    viewModel.changePin(state.oldPin, state.newPin, state.confirmPin)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Cambiar PIN")
            }
        }

        item {
            Button(
                onClick = onReport,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Reportes")
            }
        }
    }
}
