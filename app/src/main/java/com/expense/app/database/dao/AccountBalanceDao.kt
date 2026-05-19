package com.expense.app.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.expense.app.database.entity.AccountBalance
import kotlinx.coroutines.flow.Flow

@Dao
interface AccountBalanceDao {
    @Query("SELECT * FROM account_balances WHERE accountType = :accountType")
    fun getBalance(accountType: String): Flow<AccountBalance?>

    @Query("SELECT * FROM account_balances WHERE accountType = :accountType")
    suspend fun getBalanceOnce(accountType: String): AccountBalance?

    @Query("SELECT * FROM account_balances")
    fun getAllBalances(): Flow<List<AccountBalance>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun setBalance(balance: AccountBalance)
}
