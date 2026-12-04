package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PocketMateDao {
    @Query("SELECT * FROM budget_settings WHERE id = 1")
    fun observeBudgetSettings(): Flow<BudgetSettingsEntity?>

    @Query("SELECT * FROM budget_settings WHERE id = 1")
    suspend fun getBudgetSettingsOnce(): BudgetSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBudgetSettings(settings: BudgetSettingsEntity)

    @Query("SELECT * FROM transactions ORDER BY date DESC, createdAt DESC")
    fun observeTransactions(): Flow<List<TransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(tx: TransactionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransactions(items: List<TransactionEntity>)

    @Update
    suspend fun updateTransaction(tx: TransactionEntity)

    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteTransactionById(id: String)

    @Query("DELETE FROM transactions")
    suspend fun clearTransactions()

    @Query("SELECT * FROM extra_incomes ORDER BY createdAt DESC")
    fun observeExtraIncomes(): Flow<List<ExtraIncomeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExtraIncome(item: ExtraIncomeEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExtraIncomes(items: List<ExtraIncomeEntity>)

    @Query("DELETE FROM extra_incomes WHERE id = :id")
    suspend fun deleteExtraIncomeById(id: String)

    @Query("DELETE FROM extra_incomes")
    suspend fun clearExtraIncomes()

    @Query("SELECT * FROM splits ORDER BY createdAt DESC")
    fun observeSplits(): Flow<List<SplitEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSplit(split: SplitEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSplits(items: List<SplitEntity>)

    @Query("UPDATE splits SET settled = :settled WHERE id = :id")
    suspend fun updateSplitSettled(id: String, settled: Boolean)

    @Query("DELETE FROM splits WHERE id = :id")
    suspend fun deleteSplitById(id: String)

    @Query("DELETE FROM splits")
    suspend fun clearSplits()

    @Query("SELECT * FROM savings_goals ORDER BY createdAt DESC")
    fun observeSavingsGoals(): Flow<List<SavingsGoalEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavingsGoal(goal: SavingsGoalEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavingsGoals(items: List<SavingsGoalEntity>)

    @Query("UPDATE savings_goals SET saved = :saved WHERE id = :id")
    suspend fun updateGoalSaved(id: String, saved: Double)

    @Query("DELETE FROM savings_goals WHERE id = :id")
    suspend fun deleteGoalById(id: String)

    @Query("DELETE FROM savings_goals")
    suspend fun clearSavingsGoals()

    @Query("SELECT * FROM past_months ORDER BY createdAt DESC")
    fun observePastMonths(): Flow<List<PastMonthEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPastMonth(month: PastMonthEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPastMonths(items: List<PastMonthEntity>)

    @Query("DELETE FROM past_months WHERE id = :id")
    suspend fun deletePastMonthById(id: String)

    @Query("DELETE FROM past_months")
    suspend fun clearPastMonths()

    @Transaction
    suspend fun archiveAndResetMonth(archive: PastMonthEntity) {
        insertPastMonth(archive)
        clearTransactions()
        clearExtraIncomes()
    }

    @Transaction
    suspend fun restoreFullSnapshot(
        settings: BudgetSettingsEntity,
        transactions: List<TransactionEntity>,
        extraIncomes: List<ExtraIncomeEntity>,
        splits: List<SplitEntity>,
        goals: List<SavingsGoalEntity>,
        pastMonths: List<PastMonthEntity>
    ) {
        upsertBudgetSettings(settings)
        clearTransactions()
        clearExtraIncomes()
        clearSplits()
        clearSavingsGoals()
        clearPastMonths()
        if (transactions.isNotEmpty()) insertTransactions(transactions)
        if (extraIncomes.isNotEmpty()) insertExtraIncomes(extraIncomes)
        if (splits.isNotEmpty()) insertSplits(splits)
        if (goals.isNotEmpty()) insertSavingsGoals(goals)
        if (pastMonths.isNotEmpty()) insertPastMonths(pastMonths)
    }
}
