package com.example.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.ExtraIncomeEntity
import com.example.data.local.PastMonthEntity
import com.example.data.local.PocketMateDatabase
import com.example.data.local.SavingsGoalEntity
import com.example.data.local.SplitEntity
import com.example.data.local.TransactionEntity
import com.example.data.repository.PocketMateRepository
import com.example.ui.model.PocketMateCatalog
import com.example.ui.model.currentMonthMeta
import com.example.ui.model.formatInr
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

enum class PocketTab {
    DASHBOARD,
    SPLITS,
    SAVINGS,
    ARCHIVE
}

enum class ModeFilter(val label: String) {
    ALL("All"),
    UPI("UPI"),
    CASH("Cash")
}

enum class ChartKind {
    DOUGHNUT,
    BAR
}

data class CategorySpendSlice(
    val categoryId: String,
    val label: String,
    val emoji: String,
    val amount: Double,
    val color: androidx.compose.ui.graphics.Color
)

data class PocketMateUiState(
    val activeTab: PocketTab = PocketTab.DASHBOARD,
    val darkModeOverride: Boolean? = null,
    val monthLabel: String = currentMonthMeta().monthName,
    val daysLeftInMonth: Int = currentMonthMeta().daysLeft,
    val monthlyAllowance: Double = 3000.0,
    val extraIncomes: List<ExtraIncomeEntity> = emptyList(),
    val transactions: List<TransactionEntity> = emptyList(),
    val filteredTransactions: List<TransactionEntity> = emptyList(),
    val splits: List<SplitEntity> = emptyList(),
    val goals: List<SavingsGoalEntity> = emptyList(),
    val pastMonths: List<PastMonthEntity> = emptyList(),
    val modeFilter: ModeFilter = ModeFilter.ALL,
    val chartKind: ChartKind = ChartKind.DOUGHNUT,
    val categorySlices: List<CategorySpendSlice> = emptyList(),
    val totalPool: Double = 3000.0,
    val totalSpent: Double = 0.0,
    val remainingBalance: Double = 3000.0,
    val dailySafeToSpend: Double = 100.0,
    val spentPercent: Int = 0,
    val currentMonthTxCount: Int = 0,
    val totalLentPending: Double = 0.0,
    val totalBorrowedPending: Double = 0.0,
    val showExpenseSheet: Boolean = false,
    val editingTransaction: TransactionEntity? = null,
    val presetCategory: String? = null,
    val showBudgetSheet: Boolean = false,
    val showGoalSheet: Boolean = false,
    val showSplitSheet: Boolean = false,
    val showNewMonthDialog: Boolean = false,
    val showBackupSheet: Boolean = false,
    val isRefreshing: Boolean = false
)

private data class LocalControlsState(
    val activeTab: PocketTab = PocketTab.DASHBOARD,
    val modeFilter: ModeFilter = ModeFilter.ALL,
    val chartKind: ChartKind = ChartKind.DOUGHNUT,
    val showExpenseSheet: Boolean = false,
    val editingTransaction: TransactionEntity? = null,
    val presetCategory: String? = null,
    val showBudgetSheet: Boolean = false,
    val showGoalSheet: Boolean = false,
    val showSplitSheet: Boolean = false,
    val showNewMonthDialog: Boolean = false,
    val showBackupSheet: Boolean = false,
    val isRefreshing: Boolean = false,
    val refreshTick: Int = 0
)

private data class DbSnapshotBundle(
    val allowance: Double,
    val darkMode: Boolean?,
    val transactions: List<TransactionEntity>,
    val extraIncomes: List<ExtraIncomeEntity>,
    val splits: List<SplitEntity>,
    val goals: List<SavingsGoalEntity>,
    val pastMonths: List<PastMonthEntity>
)

class PocketMateViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = PocketMateDatabase.getInstance(application).pocketMateDao()
    private val repository = PocketMateRepository(dao)

    private val localControls = MutableStateFlow(LocalControlsState())

    private val _toastMessages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toastMessages: SharedFlow<String> = _toastMessages.asSharedFlow()

    private val dbSnapshotFlow = combine(
        repository.budgetSettings,
        repository.transactions,
        repository.extraIncomes,
        repository.splits,
        repository.savingsGoals
    ) { settings, txs, incomes, splits, goals ->
        DbSnapshotBundle(
            allowance = settings.monthlyAllowance,
            darkMode = settings.darkMode,
            transactions = txs,
            extraIncomes = incomes,
            splits = splits,
            goals = goals,
            pastMonths = emptyList()
        )
    }.combine(repository.pastMonths) { bundle, pastMonths ->
        bundle.copy(pastMonths = pastMonths)
    }

    val uiState: StateFlow<PocketMateUiState> = combine(dbSnapshotFlow, localControls) { db, ui ->
        val meta = currentMonthMeta()
        val monthExtra = db.extraIncomes
            .filter { it.date.startsWith(meta.currentMonthPrefix) }
            .sumOf { it.amount }
        val totalPool = db.allowance + monthExtra
        val monthTxs = db.transactions.filter { it.date.startsWith(meta.currentMonthPrefix) }
        val totalSpent = monthTxs.sumOf { it.amount }
        val remaining = totalPool - totalSpent
        val dailySafe = if (remaining > 0) kotlin.math.floor(remaining / meta.daysLeft) else 0.0
        val spentPct = if (totalPool > 0) {
            ((totalSpent / totalPool) * 100.0).roundToInt().coerceIn(0, 999)
        } else 0

        val filteredTxs = when (ui.modeFilter) {
            ModeFilter.ALL -> db.transactions
            ModeFilter.UPI -> db.transactions.filter { it.mode.equals("UPI", ignoreCase = true) }
            ModeFilter.CASH -> db.transactions.filter { it.mode.equals("Cash", ignoreCase = true) }
        }

        val totalsByCat = mutableMapOf<String, Double>()
        monthTxs.forEach { tx ->
            totalsByCat[tx.category] = (totalsByCat[tx.category] ?: 0.0) + tx.amount
        }

        val slices = PocketMateCatalog.CATEGORIES.mapNotNull { cat ->
            val amt = totalsByCat[cat.id] ?: 0.0
            if (amt > 0.0) {
                CategorySpendSlice(
                    categoryId = cat.id,
                    label = cat.label,
                    emoji = cat.emoji,
                    amount = amt,
                    color = cat.color
                )
            } else null
        }

        val lentPending = db.splits.filter { !it.settled && it.type == "LENT" }.sumOf { it.amount }
        val borrowedPending = db.splits.filter { !it.settled && it.type == "BORROWED" }.sumOf { it.amount }

        PocketMateUiState(
            activeTab = ui.activeTab,
            darkModeOverride = db.darkMode,
            monthLabel = meta.monthName,
            daysLeftInMonth = meta.daysLeft,
            monthlyAllowance = db.allowance,
            extraIncomes = db.extraIncomes,
            transactions = db.transactions,
            filteredTransactions = filteredTxs,
            splits = db.splits,
            goals = db.goals,
            pastMonths = db.pastMonths,
            modeFilter = ui.modeFilter,
            chartKind = ui.chartKind,
            categorySlices = slices,
            totalPool = totalPool,
            totalSpent = totalSpent,
            remainingBalance = remaining,
            dailySafeToSpend = dailySafe,
            spentPercent = spentPct,
            currentMonthTxCount = monthTxs.size,
            totalLentPending = lentPending,
            totalBorrowedPending = borrowedPending,
            showExpenseSheet = ui.showExpenseSheet,
            editingTransaction = ui.editingTransaction,
            presetCategory = ui.presetCategory,
            showBudgetSheet = ui.showBudgetSheet,
            showGoalSheet = ui.showGoalSheet,
            showSplitSheet = ui.showSplitSheet,
            showNewMonthDialog = ui.showNewMonthDialog,
            showBackupSheet = ui.showBackupSheet,
            isRefreshing = ui.isRefreshing
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = PocketMateUiState()
    )

    init {
        viewModelScope.launch {
            repository.seedInitialDataIfNeeded()
        }
    }

    fun selectTab(tab: PocketTab) {
        localControls.update { it.copy(activeTab = tab) }
    }

    fun setModeFilter(filter: ModeFilter) {
        localControls.update { it.copy(modeFilter = filter) }
    }

    fun toggleChartKind() {
        localControls.update {
            val next = if (it.chartKind == ChartKind.DOUGHNUT) ChartKind.BAR else ChartKind.DOUGHNUT
            it.copy(chartKind = next)
        }
    }

    fun toggleDarkMode(currentlyDark: Boolean) {
        viewModelScope.launch {
            repository.setDarkMode(!currentlyDark)
        }
    }

    fun refreshDashboard() {
        viewModelScope.launch {
            localControls.update { it.copy(isRefreshing = true, refreshTick = it.refreshTick + 1) }
            kotlinx.coroutines.delay(350)
            localControls.update { it.copy(isRefreshing = false) }
            val state = uiState.value
            _toastMessages.tryEmit(
                "Refreshed! Remaining ${formatInr(state.remainingBalance)} • Safe ${formatInr(state.dailySafeToSpend)}/day"
            )
        }
    }

    fun openExpenseSheet(presetCategory: String? = null, txToEdit: TransactionEntity? = null) {
        localControls.update {
            it.copy(
                showExpenseSheet = true,
                presetCategory = presetCategory,
                editingTransaction = txToEdit
            )
        }
    }

    fun closeExpenseSheet() {
        localControls.update {
            it.copy(showExpenseSheet = false, presetCategory = null, editingTransaction = null)
        }
    }

    fun setBudgetSheetVisible(visible: Boolean) {
        localControls.update { it.copy(showBudgetSheet = visible) }
    }

    fun setGoalSheetVisible(visible: Boolean) {
        localControls.update { it.copy(showGoalSheet = visible) }
    }

    fun setSplitSheetVisible(visible: Boolean) {
        localControls.update { it.copy(showSplitSheet = visible) }
    }

    fun setNewMonthDialogVisible(visible: Boolean) {
        localControls.update { it.copy(showNewMonthDialog = visible) }
    }

    fun setBackupSheetVisible(visible: Boolean) {
        localControls.update { it.copy(showBackupSheet = visible) }
    }

    fun saveExpense(amount: Double, category: String, mode: String, note: String, date: String) {
        val editing = localControls.value.editingTransaction
        closeExpenseSheet()
        viewModelScope.launch {
            if (editing != null) {
                repository.updateExpense(editing, amount, category, mode, note, date)
                _toastMessages.tryEmit("Updated expense to ${formatInr(amount)}")
            } else {
                repository.addExpense(amount, category, mode, note, date)
                _toastMessages.tryEmit("Logged ${formatInr(amount)} ($mode)")
            }
        }
    }

    fun deleteExpense(tx: TransactionEntity) {
        viewModelScope.launch {
            repository.deleteExpense(tx.id)
            _toastMessages.tryEmit("Expense deleted")
        }
    }

    fun updateAllowance(amount: Double) {
        viewModelScope.launch {
            repository.updateMonthlyAllowance(amount)
            _toastMessages.tryEmit("Monthly allowance set to ${formatInr(amount)}")
        }
    }

    fun addExtraIncome(amount: Double, source: String) {
        viewModelScope.launch {
            repository.addExtraIncome(amount, source)
            _toastMessages.tryEmit("Added ${formatInr(amount)} extra money!")
        }
    }

    fun deleteExtraIncome(id: String) {
        viewModelScope.launch {
            repository.deleteExtraIncome(id)
            _toastMessages.tryEmit("Removed extra money entry")
        }
    }

    fun addSavingsGoal(name: String, target: Double, saved: Double) {
        setGoalSheetVisible(false)
        viewModelScope.launch {
            repository.addSavingsGoal(name, target, saved)
            _toastMessages.tryEmit("Savings jar \"$name\" created!")
        }
    }

    fun topUpGoal(goal: SavingsGoalEntity, addAmount: Double) {
        viewModelScope.launch {
            repository.topUpSavingsGoal(goal, addAmount)
            _toastMessages.tryEmit("Added ${formatInr(addAmount)} to ${goal.name}!")
        }
    }

    fun deleteGoal(id: String) {
        viewModelScope.launch {
            repository.deleteSavingsGoal(id)
            _toastMessages.tryEmit("Goal removed")
        }
    }

    fun addSplit(friend: String, amount: Double, type: String, note: String) {
        setSplitSheetVisible(false)
        viewModelScope.launch {
            repository.addSplit(friend, amount, type, note)
            val msg = if (type == "LENT") {
                "$friend owes you ${formatInr(amount)}"
            } else {
                "You owe $friend ${formatInr(amount)}"
            }
            _toastMessages.tryEmit(msg)
        }
    }

    fun toggleSettleSplit(split: SplitEntity) {
        viewModelScope.launch {
            repository.toggleSettleSplit(split)
            val msg = if (!split.settled) "Settled with ${split.friend}!" else "Marked as unsettled"
            _toastMessages.tryEmit(msg)
        }
    }

    fun deleteSplit(id: String) {
        viewModelScope.launch {
            repository.deleteSplit(id)
            _toastMessages.tryEmit("Split entry deleted")
        }
    }

    fun archiveAndResetMonth() {
        val current = uiState.value
        setNewMonthDialogVisible(false)
        viewModelScope.launch {
            repository.archiveAndResetMonth(
                monthLabel = current.monthLabel,
                totalPool = current.totalPool,
                totalSpent = current.totalSpent,
                remaining = current.remainingBalance,
                txCount = current.currentMonthTxCount
            )
            _toastMessages.tryEmit(
                "Archived ${current.monthLabel} & reset balance to ${formatInr(current.monthlyAllowance)}!"
            )
        }
    }

    fun deletePastMonth(id: String) {
        viewModelScope.launch {
            repository.deletePastMonth(id)
            _toastMessages.tryEmit("Removed archived month")
        }
    }

    fun writeBackupJsonToUri(uri: Uri) {
        val snapshot = uiState.value
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val json = repository.buildBackupJson(
                        monthlyAllowance = snapshot.monthlyAllowance,
                        extraIncomes = snapshot.extraIncomes,
                        transactions = snapshot.transactions,
                        splits = snapshot.splits,
                        goals = snapshot.goals,
                        pastMonths = snapshot.pastMonths
                    )
                    getApplication<Application>().contentResolver.openOutputStream(uri)?.use { stream ->
                        stream.write(json.toByteArray(Charsets.UTF_8))
                    } ?: error("Unable to open output file")
                }
            }
            if (result.isSuccess) {
                setBackupSheetVisible(false)
                _toastMessages.tryEmit("Backup JSON saved successfully!")
            } else {
                _toastMessages.tryEmit("Failed to save backup file")
            }
        }
    }

    fun restoreBackupJsonFromUri(uri: Uri) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val raw = getApplication<Application>().contentResolver.openInputStream(uri)?.use { stream ->
                        stream.bufferedReader(Charsets.UTF_8).readText()
                    } ?: error("Unable to read selected file")
                    repository.restoreFromJson(raw).getOrThrow()
                }
            }
            if (result.isSuccess) {
                setBackupSheetVisible(false)
                _toastMessages.tryEmit("PocketMate data restored successfully!")
            } else {
                _toastMessages.tryEmit("Invalid backup file selected")
            }
        }
    }

    fun writeCsvToUri(uri: Uri) {
        val transactions = uiState.value.transactions
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val csv = repository.buildCsvContent(transactions)
                    getApplication<Application>().contentResolver.openOutputStream(uri)?.use { stream ->
                        stream.write(csv.toByteArray(Charsets.UTF_8))
                    } ?: error("Unable to open CSV file")
                }
            }
            if (result.isSuccess) {
                setBackupSheetVisible(false)
                _toastMessages.tryEmit("Expenses exported to CSV!")
            } else {
                _toastMessages.tryEmit("Failed to export CSV")
            }
        }
    }

    fun notifyMessage(msg: String) {
        _toastMessages.tryEmit(msg)
    }
}
