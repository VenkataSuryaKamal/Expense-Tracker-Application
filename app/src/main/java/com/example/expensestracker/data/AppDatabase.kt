package com.example.expensestracker.data

import android.content.Context
import androidx.room.Database
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Room
import androidx.room.RoomDatabase


@Entity(tableName = "month_sheet")
data class MonthSheet(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val month: Int,
    val year: Int,
    val income: Double = 0.0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)


@Entity(
    tableName = "expense",
    foreignKeys = [ForeignKey(
        entity = MonthSheet::class,
        parentColumns = ["id"],
        childColumns = ["monthSheetId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index(value = ["monthSheetId"])]
)
data class Expense(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val monthSheetId: Long,
    val title: String,
    val amount: Double,
    val date: Long = System.currentTimeMillis(),
    val notes: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Database(
    entities = [MonthSheet::class, Expense::class],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun monthSheetDao(): MonthSheetDao
    abstract fun expenseDao(): ExpenseDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "expense_tracker_db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
