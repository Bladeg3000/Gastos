package com.expense.app

import android.app.Application
import com.expense.app.database.AppDatabase

class ExpenseApp : Application() {

    lateinit var database: AppDatabase
        private set

    override fun onCreate() {
        super.onCreate()
        database = AppDatabase.getInstance(this)
    }
}
