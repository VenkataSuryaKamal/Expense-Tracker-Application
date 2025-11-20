package com.example.expensestracker.view

import android.app.DatePickerDialog
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.text.input.KeyboardType
import com.example.expensestracker.data.Expense
import java.text.SimpleDateFormat
import java.util.*

object Dialogs {
    @Composable
    fun ExpenseModal(
        initialExpense: Expense?,
        allowedMonth: Int?,
        allowedYear: Int?,
        onDismiss: () -> Unit,
        onSave: (title: String, amount: Double, date: Long, notes: String?) -> Unit
    ) {
        var title by remember { mutableStateOf(initialExpense?.title ?: "") }
        var amount by remember { mutableStateOf(initialExpense?.amount?.let { String.format("%.2f", it) } ?: "") }
        var notes by remember { mutableStateOf(initialExpense?.notes ?: "") }
        val baseDate = remember {
            val default = initialExpense?.date ?: System.currentTimeMillis()
            if (allowedMonth != null && allowedYear != null) {
                val min = Calendar.getInstance().apply {
                    set(allowedYear, allowedMonth - 1, 1, 0, 0, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                val lastDay = min.getActualMaximum(Calendar.DAY_OF_MONTH)
                val max = Calendar.getInstance().apply {
                    set(allowedYear, allowedMonth - 1, lastDay, 23, 59, 59)
                    set(Calendar.MILLISECOND, 999)
                }
                when {
                    default < min.timeInMillis -> min.timeInMillis
                    default > max.timeInMillis -> max.timeInMillis
                    else -> default
                }
            } else default
        }
        var pickedDate by remember { mutableStateOf(baseDate) }
        val dateFormatter = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }




        // get proper Android Context for DatePickerDialog
        val context = LocalContext.current

        Dialog(onDismissRequest = onDismiss) {
            Card(shape = RoundedCornerShape(12.dp), modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(if (initialExpense == null) "Add Expense" else "Edit Expense", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = amount,
                        onValueChange = { amount = it },
                        label = { Text("Amount") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = dateFormatter.format(Date(pickedDate)),
                            onValueChange = {},
                            readOnly = true,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        TextButton(onClick = {
                            // show native date picker using proper context
                            val cal = Calendar.getInstance().apply { timeInMillis = pickedDate }
                            val dp = DatePickerDialog(
                                context,
                                { _, y, m, d ->
                                    val c = Calendar.getInstance().apply {
                                        set(y, m, d, 0, 0, 0)
                                        set(Calendar.MILLISECOND, 0)
                                    }
                                    pickedDate = c.timeInMillis
                                },
                                cal.get(Calendar.YEAR),
                                cal.get(Calendar.MONTH),
                                cal.get(Calendar.DAY_OF_MONTH)
                            )
                            if (allowedMonth != null && allowedYear != null) {
                                val min = Calendar.getInstance().apply {
                                    set(allowedYear, allowedMonth - 1, 1, 0, 0, 0)
                                    set(Calendar.MILLISECOND, 0)
                                }
                                val lastDay = min.getActualMaximum(Calendar.DAY_OF_MONTH)
                                val max = Calendar.getInstance().apply {
                                    set(allowedYear, allowedMonth - 1, lastDay, 23, 59, 59)
                                    set(Calendar.MILLISECOND, 999)
                                }
                                dp.datePicker.minDate = min.timeInMillis
                                dp.datePicker.maxDate = max.timeInMillis
                            }
                            dp.show()
                        }) { Text("Pick Date") }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Notes (optional)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                        TextButton(onClick = onDismiss) { Text("Cancel") }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(onClick = {
                            val amt = amount.toDoubleOrNull() ?: 0.0
                            if (title.isBlank() || amt <= 0.0) return@Button
                            // check allowed month/year
                            if (allowedMonth != null && allowedYear != null) {
                                val c = Calendar.getInstance().apply { timeInMillis = pickedDate }
                                val pm = c.get(Calendar.MONTH) + 1
                                val py = c.get(Calendar.YEAR)
                                if (pm != allowedMonth || py != allowedYear) return@Button
                            }
                            onSave(title.trim(), amt, pickedDate, notes.takeIf { it.isNotBlank() })
                        }) { Text("Save") }
                    }
                }
            }
        }
    }
}
