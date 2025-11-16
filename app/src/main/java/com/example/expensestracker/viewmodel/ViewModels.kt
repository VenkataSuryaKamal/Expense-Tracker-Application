package com.example.expensestracker.viewmodel

import androidx.lifecycle.*
import com.example.expensestracker.data.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import java.text.SimpleDateFormat
import java.util.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers

data class MonthData(val monthLabel: String, val income: Double, val expenses: Double)

class MainViewModel(private val repo: repository) : ViewModel() {

    val sheetsFlow = repo.getAllSheets()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun createSheetFor(month: Int, year: Int, income: Double = 0.0) =
        viewModelScope.launch(Dispatchers.IO) {
            if (month !in 1..12) return@launch
            val existing = repo.findSheetId(month, year)
            if (existing == null) {
                repo.insertMonthSheet(MonthSheet(month = month, year = year, income = income))
            }
        }

    fun getSurplusFlow(sheetId: Long): Flow<Double> = repo.getSurplusFlow(sheetId)

    fun deleteSheet(id: Long) = viewModelScope.launch(Dispatchers.IO) {
        repo.deleteMonthSheet(id)
    }

    fun updateIncome(sheet: MonthSheet, newIncome: Double) =
        viewModelScope.launch(Dispatchers.IO) {
            repo.updateMonthSheet(
                sheet.copy(income = newIncome, updatedAt = System.currentTimeMillis())
            )
        }
}

class MonthDetailViewModel(
    private val repo: repository,
    private val sheetId: Long
) : ViewModel() {

    val sheetFlow: StateFlow<MonthSheet?> =
        repo.getSheetById(sheetId).stateIn(viewModelScope, SharingStarted.Lazily, null)

    val expensesFlow: StateFlow<List<Expense>> =
        repo.getExpensesForSheet(sheetId).stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val surplusFlow: StateFlow<Double> =
        repo.getSurplusFlow(sheetId).stateIn(viewModelScope, SharingStarted.Lazily, 0.0)

    fun addExpense(title: String, amount: Double, notes: String? = null, date: Long = System.currentTimeMillis()) =
        viewModelScope.launch(Dispatchers.IO) {
            val exp = Expense(monthSheetId = sheetId, title = title, amount = amount, date = date, notes = notes)
            repo.insertExpense(exp)
        }

    fun updateExpense(expense: Expense) =
        viewModelScope.launch(Dispatchers.IO) {
            repo.updateExpense(expense.copy(updatedAt = System.currentTimeMillis()))
        }

    fun deleteExpense(id: Long) = viewModelScope.launch(Dispatchers.IO) {
        repo.deleteExpense(id)
    }

    fun updateIncome(newIncome: Double) = viewModelScope.launch(Dispatchers.IO) {
        val sheet = sheetFlow.value ?: return@launch
        repo.updateMonthSheet(sheet.copy(income = newIncome, updatedAt = System.currentTimeMillis()))
    }

    fun deleteExpensesForSheet(sheetId: Long) = viewModelScope.launch(Dispatchers.IO) {
        repo.deleteExpensesForSheet(sheetId)
    }

    fun deleteSheetById(sheetId: Long) = viewModelScope.launch(Dispatchers.IO) {
        repo.deleteMonthSheet(sheetId)
    }
}

class ChartViewModel(private val repo: repository) : ViewModel() {

    fun lastNMonthsFlow(n: Int = 4): StateFlow<List<MonthData>> {
        val sheetsFlow = repo.getAllSheets().map { list -> list.reversed() }

        return sheetsFlow.flatMapLatest { sheets ->
            flow {
                val list = mutableListOf<MonthData>()
                for (sheet in sheets) {
                    val totalExpenses = repo.getTotalExpensesForSheetOnce(sheet.id)
                    val label = "${sheet.month}/${sheet.year}"
                    list.add(MonthData(label, sheet.income, totalExpenses))
                }
                emit(list.reversed())
            }
        }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    }

    // ChartViewModel.kt (replace lastNDaysFlow implementation)
    fun lastNDaysFlow(n: Int = 30): StateFlow<List<DaySummary>> {
        // NOTE: we ignore the 'n' parameter here and return ALL dates that exist in Room.
        // Use repo.getAllExpenses() — replace with your repo method name if different.
        val sourceFlow: Flow<List<Expense>> = repo.getAllExpenses()

        // Alternative (if you don't have getAllExpenses):
        // val sourceFlow = repo.getExpensesBetweenDates(Long.MIN_VALUE / 2, Long.MAX_VALUE / 2)

        val sdf = SimpleDateFormat("dd MMM", Locale.getDefault())

        return sourceFlow
            .map { expenses ->
                // group by day-start (00:00 local) and sum amounts
                val cal = Calendar.getInstance()
                val dayMap = linkedMapOf<Long, Double>()

                for (e in expenses) {
                    cal.timeInMillis = e.date
                    cal.set(Calendar.HOUR_OF_DAY, 0)
                    cal.set(Calendar.MINUTE, 0)
                    cal.set(Calendar.SECOND, 0)
                    cal.set(Calendar.MILLISECOND, 0)
                    val dayStart = cal.timeInMillis
                    val amt = e.amount ?: 0.0
                    dayMap[dayStart] = (dayMap[dayStart] ?: 0.0) + amt
                }

                // convert to DaySummary sorted oldest -> newest
                dayMap.toSortedMap().map { (millis, total) ->
                    DaySummary(sdf.format(Date(millis)), millis, total)
                }
            }
            .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    }

}

data class DaySummary(
    val label: String,        // e.g. "08 Nov"
    val dayStartMillis: Long, // for sorting and accurate date handling
    val total: Double         // total expense for that day
)

class ViewModelFactory(private val repo: repository, private val sheetId: Long? = null) :
    ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(MainViewModel::class.java) -> MainViewModel(repo) as T
            modelClass.isAssignableFrom(MonthDetailViewModel::class.java) -> MonthDetailViewModel(repo, sheetId ?: -1) as T
            modelClass.isAssignableFrom(ChartViewModel::class.java) -> ChartViewModel(repo) as T
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.simpleName}")
        }
    }
}
