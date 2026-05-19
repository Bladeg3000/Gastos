package com.expense.app.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.expense.app.ui.components.KeyButton
import com.expense.app.viewmodel.PinViewModel

@Composable
fun ChangePinScreen(
    onPinChanged: () -> Unit,
    viewModel: PinViewModel
) {
    val state by viewModel.state.collectAsState()
    var step by remember { mutableStateOf(0) }
    var newPin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }

    LaunchedEffect(state.pinChanged) {
        if (state.pinChanged) onPinChanged()
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Spacer(modifier = Modifier.height(40.dp))

        Box(
            modifier = Modifier
                .size(96.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Lock,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = MaterialTheme.colorScheme.primary
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Cambiar PIN",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = if (step == 0) "Ingresa tu nuevo PIN de 4 d\u00EDgitos"
            else "Vuelve a ingresar el nuevo PIN",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(32.dp))

        val currentPin = if (step == 0) newPin else confirmPin
        Row(
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            for (i in 0 until 4) {
                Icon(
                    imageVector = if (i < currentPin.length) Icons.Filled.Circle else Icons.Outlined.Circle,
                    contentDescription = null,
                    modifier = Modifier.padding(horizontal = 8.dp).size(32.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        if (step == 1 && newPin != confirmPin && confirmPin.length == 4) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Los PIN no coinciden",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            for (row in listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9"))) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    for (digit in row) {
                        KeyButton(text = digit) {
                            val current = if (step == 0) newPin else confirmPin
                            if (current.length < 4) {
                                if (step == 0) {
                                    newPin += digit
                                    if (newPin.length == 4) step = 1
                                } else {
                                    confirmPin += digit
                                }
                            }
                        }
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                KeyButton(
                    text = "\u232B",
                    onClick = {
                        if (step == 0) {
                            if (newPin.isNotEmpty()) newPin = newPin.dropLast(1)
                        } else {
                            if (confirmPin.isNotEmpty()) {
                                confirmPin = confirmPin.dropLast(1)
                            } else {
                                step = 0
                            }
                        }
                    }
                )
                KeyButton(text = "0") {
                    val current = if (step == 0) newPin else confirmPin
                    if (current.length < 4) {
                        if (step == 0) {
                            newPin += "0"
                            if (newPin.length == 4) step = 1
                        } else {
                            confirmPin += "0"
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .padding(4.dp)
                        .aspectRatio(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (step == 1 && newPin == confirmPin && confirmPin.length == 4) {
            Button(
                onClick = { viewModel.saveNewPin(newPin) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.Check, contentDescription = null)
                Spacer(modifier = Modifier.padding(4.dp))
                Text("Guardar PIN")
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        if (step == 1) {
            OutlinedButton(
                onClick = { step = 0; confirmPin = "" },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Reiniciar")
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}
