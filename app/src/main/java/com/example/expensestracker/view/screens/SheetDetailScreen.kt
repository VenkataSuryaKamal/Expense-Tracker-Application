package com.example.expensestracker.view.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.expensestracker.data.Expense
import com.example.expensestracker.view.AppScaffold
import com.example.expensestracker.view.Dialogs
import com.example.expensestracker.viewmodel.MonthDetailViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun SheetDetailScreen(
    sheetId: Long,
    detailViewModel: MonthDetailViewModel,
    onBack: () -> Unit
) {
    val sheet by detailViewModel.sheetFlow.collectAsState()
    val expenses by detailViewModel.expensesFlow.collectAsState()
    val surplus by detailViewModel.surplusFlow.collectAsState()

    var showExpenseModal by remember { mutableStateOf(false) }
    var editingExpense by remember { mutableStateOf<Expense?>(null) }
    var showDeleteExpense by remember { mutableStateOf<Expense?>(null) }

    var showEditIncomeDialog by remember { mutableStateOf(false) }
    var incomeText by remember { mutableStateOf(sheet?.income?.let { String.format("%.2f", it) } ?: "") }
    var showConfirmDeleteSheet by remember { mutableStateOf(false) }

    LaunchedEffect(sheet?.income) {
        incomeText = sheet?.income?.let { String.format("%.2f", it) } ?: ""
    }

    AppScaffold(
        title = "${sheet?.month ?: "--"}/${sheet?.year ?: "--"}",
        showBack = true,
        onBack = onBack,
        floatingAction = {
            FloatingActionButton(onClick = { editingExpense = null; showExpenseModal = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add")
            }
        }
    ) { padding ->
        Column(modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Income: ₹${String.format("%.2f", sheet?.income ?: 0.0)}", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(if (surplus >= 0) "Surplus: ₹${String.format("%.2f", surplus)}" else "Deficit: ₹-${String.format("%.2f", -surplus)}")
                }

                // Right side: edit and delete icons for this sheet/income
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = {
                        // open income edit dialog
                        incomeText = sheet?.income?.let { String.format("%.2f", it) } ?: ""
                        showEditIncomeDialog = true
                    }) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit income")
                    }

                    IconButton(onClick = {
                        // confirm deletion of all expenses (and optionally the sheet)
                        showConfirmDeleteSheet = true
                    }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete month")
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))

            Text("Expenses", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))

            if (expenses.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No expenses recorded")
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxSize()) {
                    items(expenses) { expense ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // ---- Left side: Expense details ----
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 8.dp)
                                ) {
                                    Text(
                                        text = expense.title,
                                        style = MaterialTheme.typography.titleMedium
                                    )

                                    Text(
                                        text = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(expense.date)),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    Spacer(modifier = Modifier.height(4.dp))

                                    Text(
                                        text = "Amount: ₹${String.format("%.2f", expense.amount)}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )

                                    if (!expense.notes.isNullOrBlank()) {
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "Note: ${expense.notes}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                // ---- Right side: Edit & Delete icons ----
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(onClick = { editingExpense = expense; showExpenseModal = true }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit")
                                    }
                                    IconButton(onClick = { showDeleteExpense = expense }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete")
                                    }
                                }
                            }
                        }

                    }
                }
            }
        }
    }

    // show compose modal (composable) only inside composable scope => ok
    if (showExpenseModal) {
        Dialogs.ExpenseModal(
            initialExpense = editingExpense,
            allowedMonth = sheet?.month,
            allowedYear = sheet?.year,
            onDismiss = { showExpenseModal = false; editingExpense = null },
            onSave = { title, amount, date, notes ->
                if (editingExpense == null) {
                    detailViewModel.addExpense(title, amount, notes, date)
                } else {
                    val updated = editingExpense!!.copy(
                        title = title,
                        amount = amount,
                        date = date,
                        notes = notes,
                        updatedAt = System.currentTimeMillis()
                    )
                    detailViewModel.updateExpense(updated)
                }
                showExpenseModal = false
                editingExpense = null
            }
        )
    }

    showDeleteExpense?.let { expense ->
        AlertDialog(
            onDismissRequest = { showDeleteExpense = null },
            title = { Text("Delete expense") },
            text = { Text("Delete '${expense.title}'?") },
            confirmButton = {
                TextButton(onClick = {
                    detailViewModel.deleteExpense(expense.id)
                    showDeleteExpense = null
                }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { showDeleteExpense = null }) { Text("Cancel") } }
        )
    }

    if (showEditIncomeDialog) {
        AlertDialog(
            onDismissRequest = { showEditIncomeDialog = false },
            title = { Text("Edit Income") },
            text = {
                Column {
                    OutlinedTextField(
                        value = incomeText,
                        onValueChange = { incomeText = it },
                        label = { Text("Income (₹)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number)
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val newIncome = incomeText.toDoubleOrNull() ?: 0.0
                    // update only income field of sheet
                    val sheetVal = sheet
                    if (sheetVal != null) {
                        detailViewModel.updateIncome(newIncome)
                    }
                    showEditIncomeDialog = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showEditIncomeDialog = false }) { Text("Cancel") } }
        )
    }

    // Confirm delete current sheet (delete all expenses + remove sheet)
    if (showConfirmDeleteSheet) {
        AlertDialog(
            onDismissRequest = { showConfirmDeleteSheet = false },
            title = { Text("Delete month and data") },
            text = { Text("This will delete all expenses for this month and remove the month sheet. Are you sure?") },
            confirmButton = {
                TextButton(onClick = {
                    // delete all expenses for this sheet
                    detailViewModel.deleteExpensesForSheet(sheetId)
                    // delete the sheet itself as well
                    detailViewModel.deleteSheetById(sheetId)
                    showConfirmDeleteSheet = false
                    onBack()
                }) { Text("Delete All") }
            },
            dismissButton = { TextButton(onClick = { showConfirmDeleteSheet = false }) { Text("Cancel") } }
        )
    }
}
