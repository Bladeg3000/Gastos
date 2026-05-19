package com.expense.app.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.expense.app.database.dao.AccountBalanceDao
import com.expense.app.database.dao.ExpenseDao
import com.expense.app.database.dao.SettingsDao
import com.expense.app.database.entity.AccountBalance
import com.expense.app.database.entity.Expense
import com.expense.app.database.entity.SettingsEntity

@Database(
    entities = [Expense::class, AccountBalance::class, SettingsEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun expenseDao(): ExpenseDao
    abstract fun accountBalanceDao(): AccountBalanceDao
    abstract fun settingsDao(): SettingsDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "expense_tracker.db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
