package com.example.expensestracker.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onEach

class repository(private val db: AppDatabase) {

    fun getAllSheets(): Flow<List<MonthSheet>> =
        db.monthSheetDao().getAllSheets()

    fun getSheetById(id: Long): Flow<MonthSheet?> =
        db.monthSheetDao().getSheetById(id)

    suspend fun insertMonthSheet(sheet: MonthSheet): Long =
        db.monthSheetDao().insertMonthSheet(sheet)

    suspend fun updateMonthSheet(sheet: MonthSheet) =
        db.monthSheetDao().updateMonthSheet(sheet)

    suspend fun deleteMonthSheet(id: Long) =
        db.monthSheetDao().deleteMonthSheetById(id)

    suspend fun findSheetId(month: Int, year: Int): Long? =
        db.monthSheetDao().findSheetIdByMonthYear(month, year)

    fun getExpensesForSheet(sheetId: Long): Flow<List<Expense>> =
        db.expenseDao().getExpensesForSheet(sheetId)

    fun getTotalExpensesForSheet(sheetId: Long): Flow<Double> =
        db.expenseDao().getTotalExpensesForSheet(sheetId)

    suspend fun insertExpense(expense: Expense): Long =
        db.expenseDao().insertExpense(expense)

    suspend fun updateExpense(expense: Expense) =
        db.expenseDao().updateExpense(expense)

    suspend fun deleteExpense(id: Long) =
        db.expenseDao().deleteExpenseById(id)

    fun getSurplusFlow(sheetId: Long): Flow<Double> {
        val incomeFlow = getSheetById(sheetId)
        val expenseFlow = getTotalExpensesForSheet(sheetId)
        return combine(incomeFlow, expenseFlow) { sheet, total ->
            (sheet?.income ?: 0.0) - total
        }
    }

    fun getLastNMonthsData(limit: Int = 4):
            Flow<List<Pair<MonthSheet, Double>>> =
        combine(
            db.monthSheetDao().getLastNSheets(limit)
        ) { sheetsArray ->
            sheetsArray.firstOrNull()?.map { sheet ->
                val expensesFlow = db.expenseDao()
                    .getTotalExpensesForSheet(sheet.id)
                Pair(sheet, 0.0)
            } ?: emptyList()
        }

    suspend fun getTotalExpensesForSheetOnce(sheetId: Long): Double =
        db.expenseDao().getTotalExpensesForSheetOnce(sheetId)


    fun getExpensesBetweenDates(
        startMillis: Long,
        endMillis: Long
    ): Flow<List<Expense>> {
        return db.expenseDao().getExpensesBetweenDates(startMillis, endMillis)
            .onEach { list ->
                android.util.Log.d("Repo", "getExpensesBetweenDates -> ${list.size} rows")
                list.forEach { e ->
                    android.util.Log.d("Repo", "  Expense id=${e.id} sheet=${e.monthSheetId} date=${e.date} amount=${e.amount} title=${e.title}")
                }
            }
    }

    fun getAllExpenses(): Flow<List<Expense>> = db.expenseDao().getAllExpenses()



    suspend fun deleteExpensesForSheet(sheetId: Long) {
        db.expenseDao().deleteExpensesForSheet(sheetId)
    }


}
