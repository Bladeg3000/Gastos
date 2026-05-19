package com.expense.app.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "account_balances")
data class AccountBalance(
    @PrimaryKey val accountType: String,
    val balance: Double
)
