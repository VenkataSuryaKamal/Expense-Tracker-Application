package com.example.expensestracker.view.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.expensestracker.view.AppScaffold
import com.example.expensestracker.viewmodel.MainViewModel
import java.util.*

@Composable
fun CreateSheetScreen(mainViewModel: MainViewModel, onCreated: () -> Unit, onCancel: () -> Unit) {
    val cal = Calendar.getInstance()
    val defaultMonthIndex = cal.get(Calendar.MONTH)
    val defaultYear = cal.get(Calendar.YEAR)
    val months = listOf("Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec")
    val years = (defaultYear - 2 .. defaultYear + 1).toList()

    var selectedMonth by remember { mutableStateOf(defaultMonthIndex) }
    var selectedYear by remember { mutableStateOf(defaultYear) }
    var incomeText by remember { mutableStateOf("") }

    AppScaffold(title = "New Sheet", showBack = true, onBack = onCancel) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
            Text("Choose month and year", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Row {
                DropdownMenuSelector(values = months, selectedIndex = selectedMonth, onSelect = { selectedMonth = it })
                Spacer(modifier = Modifier.width(8.dp))
                DropdownMenuSelector(values = years.map { it.toString() }, selectedIndex = years.indexOf(selectedYear), onSelect = { selectedYear = years[it] })
            }
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(value = incomeText, onValueChange = { incomeText = it }, label = { Text("Starting income (optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
            Spacer(modifier = Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = {
                    val income = incomeText.toDoubleOrNull() ?: 0.0
                    mainViewModel.createSheetFor(selectedMonth + 1, selectedYear, income)
                    onCreated()
                }) { Text("Create") }
                OutlinedButton(onClick = onCancel) { Text("Cancel") }
            }
        }
    }
}

@Composable
private fun DropdownMenuSelector(values: List<String>, selectedIndex: Int, onSelect: (Int) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { expanded = true }) {
            Text(values.getOrNull(selectedIndex) ?: "Select")
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            values.forEachIndexed { idx, v ->
                DropdownMenuItem(text = { Text(v) }, onClick = { onSelect(idx); expanded = false })
            }
        }
    }
}
