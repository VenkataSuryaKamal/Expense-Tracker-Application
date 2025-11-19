package com.example.expensestracker.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertExpense(expense: Expense): Long

    @Query("SELECT * FROM expense ORDER BY date ASC")
    fun getAllExpenses(): Flow<List<Expense>>


    @Update
    suspend fun updateExpense(expense: Expense)

    @Query("DELETE FROM expense WHERE id = :id")
    suspend fun deleteExpenseById(id: Long)

    @Query("SELECT * FROM expense WHERE monthSheetId = :sheetId ORDER BY date DESC")
    fun getExpensesForSheet(sheetId: Long): Flow<List<Expense>>

    @Query("SELECT IFNULL(SUM(amount), 0) FROM expense WHERE monthSheetId = :sheetId")
    fun getTotalExpensesForSheet(sheetId: Long): Flow<Double>

    @Query("SELECT * FROM expense WHERE date BETWEEN :from AND :to ORDER BY date ASC")
    fun getExpensesBetweenDates(from: Long, to: Long): Flow<List<Expense>>

    @Query("SELECT IFNULL(SUM(amount), 0) FROM expense WHERE monthSheetId = :sheetId")
    suspend fun getTotalExpensesForSheetOnce(sheetId: Long): Double

    @Query("DELETE FROM expense WHERE monthSheetId = :sheetId")
    suspend fun deleteExpensesForSheet(sheetId: Long)


}
