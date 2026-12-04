package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "budget_settings")
data class BudgetSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val monthlyAllowance: Double = 3000.0,
    val darkMode: Boolean? = null,
    val hasSeeded: Boolean = false
)

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey val id: String,
    val amount: Double,
    val category: String,
    val mode: String, // "UPI" or "Cash"
    val note: String,
    val date: String, // yyyy-MM-dd
    val createdAt: Long
)

@Entity(tableName = "extra_incomes")
data class ExtraIncomeEntity(
    @PrimaryKey val id: String,
    val amount: Double,
    val source: String,
    val date: String,
    val createdAt: Long
)

@Entity(tableName = "splits")
data class SplitEntity(
    @PrimaryKey val id: String,
    val friend: String,
    val amount: Double,
    val type: String, // "LENT" or "BORROWED"
    val note: String,
    val settled: Boolean,
    val createdAt: Long
)

@Entity(tableName = "savings_goals")
data class SavingsGoalEntity(
    @PrimaryKey val id: String,
    val name: String,
    val target: Double,
    val saved: Double,
    val createdAt: Long
)

@Entity(tableName = "past_months")
data class PastMonthEntity(
    @PrimaryKey val id: String,
    val monthLabel: String,
    val totalPool: Double,
    val totalSpent: Double,
    val savedAmount: Double,
    val txCount: Int,
    val archivedAt: String,
    val createdAt: Long
)
