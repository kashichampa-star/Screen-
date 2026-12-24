package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(onBack: () -> Unit) {
    var display by remember { mutableStateOf("0") }
    var firstNumber by remember { mutableStateOf<Double?>(null) }
    var operation by remember { mutableStateOf<String?>(null) }
    var clearOnNext by remember { mutableStateOf(false) }

    fun onNumber(digit: String) {
        if (display == "0" || clearOnNext) {
            display = digit
            clearOnNext = false
        } else {
            display += digit
        }
    }

    fun onOp(op: String) {
        firstNumber = display.toDoubleOrNull()
        operation = op
        clearOnNext = true
    }

    fun onEquals() {
        val second = display.toDoubleOrNull()
        if (firstNumber != null && second != null && operation != null) {
            val result = when (operation) {
                "+" -> firstNumber!! + second
                "-" -> firstNumber!! - second
                "*" -> firstNumber!! * second
                "/" -> if (second != 0.0) firstNumber!! / second else Double.NaN
                else -> second
            }
            display = if (result % 1.0 == 0.0) result.toLong().toString() else result.toString()
            firstNumber = null
            operation = null
            clearOnNext = true
        }
    }

    fun onClear() {
        display = "0"
        firstNumber = null
        operation = null
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Sidebar Calculator") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("calc_back")) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(8.dp),
                contentAlignment = Alignment.BottomEnd
            ) {
                Text(
                    text = display,
                    style = MaterialTheme.typography.displayLarge,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.End,
                    modifier = Modifier.testTag("calc_display")
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CalcButton("C", Modifier.weight(1f)) { onClear() }
                    CalcButton("±", Modifier.weight(1f)) { }
                    CalcButton("%", Modifier.weight(1f)) { }
                    CalcButton("/", Modifier.weight(1f), isOp = true) { onOp("/") }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CalcButton("7", Modifier.weight(1f)) { onNumber("7") }
                    CalcButton("8", Modifier.weight(1f)) { onNumber("8") }
                    CalcButton("9", Modifier.weight(1f)) { onNumber("9") }
                    CalcButton("×", Modifier.weight(1f), isOp = true) { onOp("*") }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CalcButton("4", Modifier.weight(1f)) { onNumber("4") }
                    CalcButton("5", Modifier.weight(1f)) { onNumber("5") }
                    CalcButton("6", Modifier.weight(1f)) { onNumber("6") }
                    CalcButton("-", Modifier.weight(1f), isOp = true) { onOp("-") }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CalcButton("1", Modifier.weight(1f)) { onNumber("1") }
                    CalcButton("2", Modifier.weight(1f)) { onNumber("2") }
                    CalcButton("3", Modifier.weight(1f)) { onNumber("3") }
                    CalcButton("+", Modifier.weight(1f), isOp = true) { onOp("+") }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CalcButton("0", Modifier.weight(2f)) { onNumber("0") }
                    CalcButton(".", Modifier.weight(1f)) { onNumber(".") }
                    CalcButton("=", Modifier.weight(1f), isOp = true) { onEquals() }
                }
            }
        }
    }
}

@Composable
fun RowScope.CalcButton(text: String, modifier: Modifier = Modifier, isOp: Boolean = false, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier.height(64.dp).testTag("calc_btn_$text"),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isOp) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
            contentColor = if (isOp) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
        )
    ) {
        Text(text = text, fontSize = 22.sp, fontWeight = FontWeight.Bold)
    }
}
