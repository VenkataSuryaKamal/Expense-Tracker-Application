package com.example.expensestracker.view

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.expensestracker.data.AppDatabase
import com.example.expensestracker.data.repository
import com.example.expensestracker.ui.theme.ExpensesTrackerTheme

class MainActivity : ComponentActivity() {
    lateinit var repository: repository
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val db = AppDatabase.getInstance(applicationContext)
        repository = repository(db)
        setContent {
            ExpensesTrackerTheme {
                AppNavHost(repository)
            }
        }
    }
}