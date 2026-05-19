package com.expense.app.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val amount: Double,
    val category: String,
    val dateMillis: Long,
    val accountType: String,
    val isExpense: Boolean = true,
    val note: String = ""
)
