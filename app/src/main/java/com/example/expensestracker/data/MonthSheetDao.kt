package com.example.expensestracker.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface MonthSheetDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertMonthSheet(sheet: MonthSheet): Long

    @Update
    suspend fun updateMonthSheet(sheet: MonthSheet)

    @Query("DELETE FROM month_sheet WHERE id = :id")
    suspend fun deleteMonthSheetById(id: Long)

    @Query("SELECT * FROM month_sheet ORDER BY year DESC, month DESC")
    fun getAllSheets(): Flow<List<MonthSheet>>

    @Query("SELECT * FROM month_sheet WHERE id = :id LIMIT 1")
    fun getSheetById(id: Long): Flow<MonthSheet?>

    @Query("SELECT * FROM month_sheet ORDER BY year DESC, month DESC LIMIT :limit")
    fun getLastNSheets(limit: Int): Flow<List<MonthSheet>>

    @Query("SELECT id FROM month_sheet WHERE month = :month AND year = :year LIMIT 1")
    suspend fun findSheetIdByMonthYear(month: Int, year: Int): Long?
}
