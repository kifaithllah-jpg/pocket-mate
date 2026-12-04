package com.example.data.repository

import com.example.data.local.BudgetSettingsEntity
import com.example.data.local.ExtraIncomeEntity
import com.example.data.local.PastMonthEntity
import com.example.data.local.PocketMateDao
import com.example.data.local.SavingsGoalEntity
import com.example.data.local.SplitEntity
import com.example.data.local.TransactionEntity
import com.example.ui.model.todayIso
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PocketMateRepository(private val dao: PocketMateDao) {

    val budgetSettings: Flow<BudgetSettingsEntity> = dao.observeBudgetSettings()
        .map { it ?: BudgetSettingsEntity() }

    val transactions: Flow<List<TransactionEntity>> = dao.observeTransactions()
    val extraIncomes: Flow<List<ExtraIncomeEntity>> = dao.observeExtraIncomes()
    val splits: Flow<List<SplitEntity>> = dao.observeSplits()
    val savingsGoals: Flow<List<SavingsGoalEntity>> = dao.observeSavingsGoals()
    val pastMonths: Flow<List<PastMonthEntity>> = dao.observePastMonths()

    suspend fun seedInitialDataIfNeeded() {
        val existing = dao.getBudgetSettingsOnce()
        if (existing?.hasSeeded == true) return

        val today = todayIso()
        val now = System.currentTimeMillis()
        dao.upsertBudgetSettings(
            BudgetSettingsEntity(
                id = 1,
                monthlyAllowance = existing?.monthlyAllowance ?: 3000.0,
                darkMode = existing?.darkMode,
                hasSeeded = true
            )
        )
        dao.insertTransactions(
            listOf(
                TransactionEntity(
                    id = "demo-1",
                    amount = 65.0,
                    category = "Food & Canteen",
                    mode = "UPI",
                    note = "Cold Coffee & Sandwich",
                    date = today,
                    createdAt = now - 3_600_000L
                ),
                TransactionEntity(
                    id = "demo-2",
                    amount = 40.0,
                    category = "Bus/Auto/Metro",
                    mode = "Cash",
                    note = "Auto to Metro Station",
                    date = today,
                    createdAt = now - 7_200_000L
                )
            )
        )
        dao.insertSavingsGoal(
            SavingsGoalEntity(
                id = "goal-1",
                name = "Headphones",
                target = 2000.0,
                saved = 650.0,
                createdAt = now
            )
        )
        dao.insertSplit(
            SplitEntity(
                id = "split-1",
                friend = "Aarav",
                amount = 120.0,
                type = "LENT",
                note = "Canteen Roll & Chai",
                settled = false,
                createdAt = now
            )
        )
    }

    suspend fun updateMonthlyAllowance(amount: Double) {
        val current = dao.getBudgetSettingsOnce() ?: BudgetSettingsEntity(hasSeeded = true)
        dao.upsertBudgetSettings(current.copy(monthlyAllowance = amount, hasSeeded = true))
    }

    suspend fun setDarkMode(isDark: Boolean) {
        val current = dao.getBudgetSettingsOnce() ?: BudgetSettingsEntity(hasSeeded = true)
        dao.upsertBudgetSettings(current.copy(darkMode = isDark, hasSeeded = true))
    }

    suspend fun addExtraIncome(amount: Double, source: String) {
        val now = System.currentTimeMillis()
        dao.insertExtraIncome(
            ExtraIncomeEntity(
                id = "inc-$now",
                amount = amount,
                source = source,
                date = todayIso(),
                createdAt = now
            )
        )
    }

    suspend fun deleteExtraIncome(id: String) = dao.deleteExtraIncomeById(id)

    suspend fun addExpense(
        amount: Double,
        category: String,
        mode: String,
        note: String,
        date: String
    ) {
        val now = System.currentTimeMillis()
        val cleanNote = note.trim().ifEmpty { category }
        dao.insertTransaction(
            TransactionEntity(
                id = "tx-$now",
                amount = amount,
                category = category,
                mode = mode,
                note = cleanNote,
                date = date.ifBlank { todayIso() },
                createdAt = now
            )
        )
    }

    suspend fun updateExpense(
        existing: TransactionEntity,
        amount: Double,
        category: String,
        mode: String,
        note: String,
        date: String
    ) {
        val cleanNote = note.trim().ifEmpty { category }
        dao.updateTransaction(
            existing.copy(
                amount = amount,
                category = category,
                mode = mode,
                note = cleanNote,
                date = date.ifBlank { todayIso() }
            )
        )
    }

    suspend fun deleteExpense(id: String) = dao.deleteTransactionById(id)

    suspend fun addSavingsGoal(name: String, target: Double, saved: Double) {
        val now = System.currentTimeMillis()
        dao.insertSavingsGoal(
            SavingsGoalEntity(
                id = "goal-$now",
                name = name.trim(),
                target = target,
                saved = saved,
                createdAt = now
            )
        )
    }

    suspend fun topUpSavingsGoal(goal: SavingsGoalEntity, addAmount: Double) {
        val nextSaved = minOf(goal.target * 2.0, goal.saved + addAmount)
        dao.updateGoalSaved(goal.id, nextSaved)
    }

    suspend fun deleteSavingsGoal(id: String) = dao.deleteGoalById(id)

    suspend fun addSplit(friend: String, amount: Double, type: String, note: String) {
        val now = System.currentTimeMillis()
        dao.insertSplit(
            SplitEntity(
                id = "split-$now",
                friend = friend.trim(),
                amount = amount,
                type = type,
                note = note.trim().ifEmpty { "Canteen Split" },
                settled = false,
                createdAt = now
            )
        )
    }

    suspend fun toggleSettleSplit(split: SplitEntity) {
        dao.updateSplitSettled(split.id, !split.settled)
    }

    suspend fun deleteSplit(id: String) = dao.deleteSplitById(id)

    suspend fun archiveAndResetMonth(
        monthLabel: String,
        totalPool: Double,
        totalSpent: Double,
        remaining: Double,
        txCount: Int
    ) {
        val now = System.currentTimeMillis()
        dao.archiveAndResetMonth(
            PastMonthEntity(
                id = "pm-$now",
                monthLabel = monthLabel,
                totalPool = totalPool,
                totalSpent = totalSpent,
                savedAmount = remaining,
                txCount = txCount,
                archivedAt = todayIso(),
                createdAt = now
            )
        )
    }

    suspend fun deletePastMonth(id: String) = dao.deletePastMonthById(id)

    fun buildBackupJson(
        monthlyAllowance: Double,
        extraIncomes: List<ExtraIncomeEntity>,
        transactions: List<TransactionEntity>,
        splits: List<SplitEntity>,
        goals: List<SavingsGoalEntity>,
        pastMonths: List<PastMonthEntity>
    ): String {
        val isoTimestamp = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
            .format(Date())

        val dataObj = JSONObject().apply {
            put("monthlyAllowance", monthlyAllowance)
            put("extraIncomes", JSONArray().apply {
                extraIncomes.forEach { inc ->
                    put(JSONObject().apply {
                        put("id", inc.id)
                        put("amount", inc.amount)
                        put("source", inc.source)
                        put("date", inc.date)
                        put("createdAt", inc.createdAt)
                    })
                }
            })
            put("transactions", JSONArray().apply {
                transactions.forEach { tx ->
                    put(JSONObject().apply {
                        put("id", tx.id)
                        put("amount", tx.amount)
                        put("category", tx.category)
                        put("mode", tx.mode)
                        put("note", tx.note)
                        put("date", tx.date)
                        put("createdAt", tx.createdAt)
                    })
                }
            })
            put("splits", JSONArray().apply {
                splits.forEach { sp ->
                    put(JSONObject().apply {
                        put("id", sp.id)
                        put("friend", sp.friend)
                        put("amount", sp.amount)
                        put("type", sp.type)
                        put("note", sp.note)
                        put("settled", sp.settled)
                        put("createdAt", sp.createdAt)
                    })
                }
            })
            put("goals", JSONArray().apply {
                goals.forEach { g ->
                    put(JSONObject().apply {
                        put("id", g.id)
                        put("name", g.name)
                        put("target", g.target)
                        put("saved", g.saved)
                        put("createdAt", g.createdAt)
                    })
                }
            })
            put("pastMonths", JSONArray().apply {
                pastMonths.forEach { pm ->
                    put(JSONObject().apply {
                        put("id", pm.id)
                        put("monthLabel", pm.monthLabel)
                        put("totalPool", pm.totalPool)
                        put("totalSpent", pm.totalSpent)
                        put("savedAmount", pm.savedAmount)
                        put("txCount", pm.txCount)
                        put("archivedAt", pm.archivedAt)
                        put("createdAt", pm.createdAt)
                    })
                }
            })
        }

        return JSONObject().apply {
            put("app", "PocketMate")
            put("version", 1)
            put("exportedAt", isoTimestamp)
            put("data", dataObj)
        }.toString(2)
    }

    suspend fun restoreFromJson(rawJson: String): Result<Unit> {
        return runCatching {
            val root = JSONObject(rawJson)
            val data = if (root.has("data")) root.getJSONObject("data") else root
            if (!data.has("monthlyAllowance") && !data.has("transactions")) {
                error("Invalid backup format")
            }

            val currentSettings = dao.getBudgetSettingsOnce()
            val allowance = data.optDouble("monthlyAllowance", 3000.0)
            val now = System.currentTimeMillis()

            val extraList = buildList {
                val arr = data.optJSONArray("extraIncomes") ?: JSONArray()
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        ExtraIncomeEntity(
                            id = obj.optString("id").ifBlank { "inc-${now + i}" },
                            amount = obj.optDouble("amount", 0.0),
                            source = obj.optString("source", "Gift / Parents"),
                            date = obj.optString("date", todayIso()),
                            createdAt = obj.optLong("createdAt", now + i)
                        )
                    )
                }
            }

            val txList = buildList {
                val arr = data.optJSONArray("transactions") ?: JSONArray()
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        TransactionEntity(
                            id = obj.optString("id").ifBlank { "tx-${now + i}" },
                            amount = obj.optDouble("amount", 0.0),
                            category = obj.optString("category", "Miscellaneous"),
                            mode = obj.optString("mode", "UPI"),
                            note = obj.optString("note", "Expense"),
                            date = obj.optString("date", todayIso()),
                            createdAt = obj.optLong("createdAt", now + i)
                        )
                    )
                }
            }

            val splitList = buildList {
                val arr = data.optJSONArray("splits") ?: JSONArray()
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        SplitEntity(
                            id = obj.optString("id").ifBlank { "split-${now + i}" },
                            friend = obj.optString("friend", "Friend"),
                            amount = obj.optDouble("amount", 0.0),
                            type = obj.optString("type", "LENT"),
                            note = obj.optString("note", "Canteen Split"),
                            settled = obj.optBoolean("settled", false),
                            createdAt = obj.optLong("createdAt", now + i)
                        )
                    )
                }
            }

            val goalList = buildList {
                val arr = data.optJSONArray("goals") ?: JSONArray()
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        SavingsGoalEntity(
                            id = obj.optString("id").ifBlank { "goal-${now + i}" },
                            name = obj.optString("name", "Savings Goal"),
                            target = obj.optDouble("target", 1000.0),
                            saved = obj.optDouble("saved", 0.0),
                            createdAt = obj.optLong("createdAt", now + i)
                        )
                    )
                }
            }

            val pastMonthList = buildList {
                val arr = data.optJSONArray("pastMonths") ?: JSONArray()
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        PastMonthEntity(
                            id = obj.optString("id").ifBlank { "pm-${now + i}" },
                            monthLabel = obj.optString("monthLabel", "Past Month"),
                            totalPool = obj.optDouble("totalPool", 0.0),
                            totalSpent = obj.optDouble("totalSpent", 0.0),
                            savedAmount = obj.optDouble("savedAmount", 0.0),
                            txCount = obj.optInt("txCount", 0),
                            archivedAt = obj.optString("archivedAt", todayIso()),
                            createdAt = obj.optLong("createdAt", now + i)
                        )
                    )
                }
            }

            dao.restoreFullSnapshot(
                settings = BudgetSettingsEntity(
                    id = 1,
                    monthlyAllowance = allowance,
                    darkMode = currentSettings?.darkMode,
                    hasSeeded = true
                ),
                transactions = txList,
                extraIncomes = extraList,
                splits = splitList,
                goals = goalList,
                pastMonths = pastMonthList
            )
        }
    }

    fun buildCsvContent(transactions: List<TransactionEntity>): String {
        val header = "Date,Category,Payment Mode,Amount (INR),Note"
        val rows = transactions.map { tx ->
            val escapedCat = "\"${tx.category.replace("\"", "\"\"")}\""
            val escapedNote = "\"${tx.note.replace("\"", "\"\"")}\""
            "${tx.date},$escapedCat,${tx.mode},${tx.amount.toInt()},$escapedNote"
        }
        return (listOf(header) + rows).joinToString("\n")
    }
}
