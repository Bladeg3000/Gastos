package com.expense.app.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.expense.app.database.entity.Expense
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {
    @Query("SELECT * FROM expenses ORDER BY dateMillis DESC")
    fun getAllExpenses(): Flow<List<Expense>>

    @Query("SELECT * FROM expenses WHERE dateMillis BETWEEN :startMillis AND :endMillis ORDER BY dateMillis DESC")
    fun getExpensesBetween(startMillis: Long, endMillis: Long): Flow<List<Expense>>

    @Query("SELECT * FROM expenses WHERE dateMillis BETWEEN :startMillis AND :endMillis ORDER BY dateMillis DESC")
    suspend fun getExpensesBetweenList(startMillis: Long, endMillis: Long): List<Expense>

    @Query("SELECT SUM(amount) FROM expenses WHERE isExpense = 1 AND dateMillis BETWEEN :startMillis AND :endMillis")
    fun getTotalExpenses(startMillis: Long, endMillis: Long): Flow<Double?>

    @Query("SELECT SUM(amount) FROM expenses WHERE isExpense = 0 AND dateMillis BETWEEN :startMillis AND :endMillis")
    fun getTotalIncome(startMillis: Long, endMillis: Long): Flow<Double?>

    @Query("SELECT category, SUM(amount) as total FROM expenses WHERE isExpense = 1 AND dateMillis BETWEEN :startMillis AND :endMillis GROUP BY category ORDER BY total DESC")
    fun getExpensesByCategory(startMillis: Long, endMillis: Long): Flow<List<CategoryTotal>>

    @Query("SELECT SUM(amount) FROM expenses WHERE isExpense = 1 AND accountType = :accountType")
    fun getTotalExpensesByAccount(accountType: String): Flow<Double?>

    @Query("SELECT SUM(amount) FROM expenses WHERE isExpense = 0 AND accountType = :accountType")
    fun getTotalIncomeByAccount(accountType: String): Flow<Double?>

    @Query("SELECT * FROM expenses WHERE isExpense = 1 AND accountType = :accountType")
    fun getExpensesByAccount(accountType: String): Flow<List<Expense>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(expense: Expense): Long

    @Update
    suspend fun update(expense: Expense)

    @Delete
    suspend fun delete(expense: Expense)

    @Query("DELETE FROM expenses WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM expenses WHERE id = :id")
    suspend fun getById(id: Long): Expense?
}

data class CategoryTotal(
    val category: String,
    val total: Double
)
