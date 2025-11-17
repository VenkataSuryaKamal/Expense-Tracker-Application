package com.example.expensestracker.view.screens


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.expensestracker.data.MonthSheet
import com.example.expensestracker.view.AppScaffold
import com.example.expensestracker.viewmodel.MainViewModel
import androidx.compose.material.icons.filled.List
import androidx.compose.ui.text.style.TextOverflow
import kotlin.math.max

@Composable
fun HomeScreen(
    mainViewModel: MainViewModel,
    onOpenSheet: (Long) -> Unit,
    onCreate: () -> Unit,
    onCharts: () -> Unit
) {
    val sheets by mainViewModel.sheetsFlow.collectAsState()
    // show top summary and sheet list on the right / below for different visual composition
    AppScaffold(title = "Expenses Tracker", showBack = false) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Card(
                    modifier = Modifier
                        .wrapContentWidth()
                        .padding(8.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(16.dp)
                            .wrapContentWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            "Quick Actions",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(onClick = onCreate) {
                                Text("New Month")
                            }
                            OutlinedButton(onClick = onCharts) {
                                Text("View Charts")
                            }
                        }
                    }
                }
            }


            Spacer(modifier = Modifier.height(12.dp))

            Text("All Sheets", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))

            if (sheets.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No sheets yet. Click New Month to create.")
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxSize()) {
                    items(sheets) { sheet -> SheetListRow(sheet = sheet, mainViewModel = mainViewModel, onOpen = { onOpenSheet(sheet.id) }) }
                }
            }
        }
    }
}

@Composable
private fun SheetListRow(sheet: MonthSheet, mainViewModel: MainViewModel, onOpen: () -> Unit) {
    val surplus by mainViewModel.getSurplusFlow(sheet.id).collectAsState(initial = 0.0)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left: flexible column
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp) // give some breathing room
            ) {
                Text(
                    text = "${sheet.month}/${sheet.year}",
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Income: ₹${String.format("%.2f", sheet.income)}",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Right: only as wide as needed, aligned to end
            Column(
                modifier = Modifier
                    .wrapContentWidth(align = Alignment.End)
                    .widthIn(min = 72.dp), // ensure a minimum width so button isn't too tiny
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = if (surplus >= 0) "₹${String.format("%.2f", surplus)}"
                    else "-₹${String.format("%.2f", -surplus)}",
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Use Button or OutlinedButton so label is visible in most themes
                Button(
                    onClick = onOpen,
                ) {
                    Text("Open", maxLines = 1)
                }
            }
        }
    }
}
