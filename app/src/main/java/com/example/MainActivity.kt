package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.AddSplitSheet
import com.example.ui.components.BackupRestoreSheet
import com.example.ui.components.BudgetSetupSheet
import com.example.ui.components.ExpenseEntrySheet
import com.example.ui.components.NewGoalSheet
import com.example.ui.components.NewMonthDialog
import com.example.ui.model.todayIso
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.PastMonthsScreen
import com.example.ui.screens.SavingsJarScreen
import com.example.ui.screens.SplitsScreen
import com.example.ui.theme.BrandIndigo500
import com.example.ui.theme.LocalPocketMateColors
import com.example.ui.theme.PocketMateTheme
import com.example.ui.viewmodel.PocketMateUiState
import com.example.ui.viewmodel.PocketMateViewModel
import com.example.ui.viewmodel.PocketTab

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: PocketMateViewModel = viewModel()
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val isDark = state.darkModeOverride ?: systemDark

            PocketMateTheme(darkTheme = isDark) {
                PocketMateApp(
                    state = state,
                    isDark = isDark,
                    viewModel = viewModel
                )
            }
        }
    }
}

private data class NavDestination(
    val tab: PocketTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val POCKET_TABS = listOf(
    NavDestination(
        tab = PocketTab.DASHBOARD,
        labelRes = R.string.nav_dashboard,
        selectedIcon = Icons.Rounded.Dashboard,
        unselectedIcon = Icons.Outlined.Dashboard
    ),
    NavDestination(
        tab = PocketTab.SPLITS,
        labelRes = R.string.nav_splits,
        selectedIcon = Icons.Rounded.Group,
        unselectedIcon = Icons.Outlined.Group
    ),
    NavDestination(
        tab = PocketTab.SAVINGS,
        labelRes = R.string.nav_savings,
        selectedIcon = Icons.Rounded.AccountBalanceWallet,
        unselectedIcon = Icons.Outlined.AccountBalanceWallet
    ),
    NavDestination(
        tab = PocketTab.ARCHIVE,
        labelRes = R.string.nav_archive,
        selectedIcon = Icons.Rounded.History,
        unselectedIcon = Icons.Outlined.History
    )
)

@Composable
private fun PocketMateApp(
    state: PocketMateUiState,
    isDark: Boolean,
    viewModel: PocketMateViewModel
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.toastMessages.collect { msg ->
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg)
        }
    }

    // Back navigation returns from secondary tabs to Dashboard
    BackHandler(enabled = state.activeTab != PocketTab.DASHBOARD) {
        viewModel.selectTab(PocketTab.DASHBOARD)
    }

    // SAF Document Launchers (Zero storage permission required)
    val backupJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) viewModel.writeBackupJsonToUri(uri)
    }

    val restoreJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) viewModel.restoreBackupJsonFromUri(uri)
    }

    val exportCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) viewModel.writeCsvToUri(uri)
    }

    val triggerCsvExport = {
        if (state.transactions.isEmpty()) {
            viewModel.notifyMessage("No transactions to export yet!")
        } else {
            exportCsvLauncher.launch("PocketMate_Expenses_${todayIso()}.csv")
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                PocketMateTopBar(
                    monthLabel = state.monthLabel,
                    isDark = isDark,
                    isRefreshing = state.isRefreshing,
                    onRefresh = { viewModel.refreshDashboard() },
                    onNewMonth = { viewModel.setNewMonthDialogVisible(true) },
                    onBackup = { viewModel.setBackupSheetVisible(true) },
                    onBudgetSetup = { viewModel.setBudgetSheetVisible(true) },
                    onToggleTheme = { viewModel.toggleDarkMode(isDark) }
                )
            },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        windowInsets = WindowInsets.navigationBars,
                        tonalElevation = 3.dp
                    ) {
                        POCKET_TABS.forEachIndexed { index, dest ->
                            if (index == 2) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    FloatingActionButton(
                                        onClick = { viewModel.openExpenseSheet() },
                                        modifier = Modifier
                                            .size(52.dp)
                                            .testTag("fab_add_expense"),
                                        shape = CircleShape,
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary,
                                        elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Add,
                                            contentDescription = stringResource(R.string.cd_add_expense),
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                }
                            }
                            val selected = state.activeTab == dest.tab
                            val label = stringResource(dest.labelRes)
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = {
                                    Text(
                                        text = label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier.testTag("nav_${dest.tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail(
                        modifier = Modifier.fillMaxHeight(),
                        containerColor = MaterialTheme.colorScheme.surface,
                        header = {
                            FloatingActionButton(
                                onClick = { viewModel.openExpenseSheet() },
                                modifier = Modifier
                                    .padding(top = 8.dp, bottom = 12.dp)
                                    .size(52.dp)
                                    .testTag("fab_add_expense"),
                                shape = CircleShape,
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = stringResource(R.string.cd_add_expense),
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                    ) {
                        POCKET_TABS.forEach { dest ->
                            val selected = state.activeTab == dest.tab
                            val label = stringResource(dest.labelRes)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label) },
                                modifier = Modifier.testTag("nav_${dest.tab.name.lowercase()}")
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    when (state.activeTab) {
                        PocketTab.DASHBOARD -> DashboardScreen(
                            state = state,
                            onOpenBudgetSetup = { viewModel.setBudgetSheetVisible(true) },
                            onQuickCategoryTap = { catId -> viewModel.openExpenseSheet(presetCategory = catId) },
                            onToggleChartKind = { viewModel.toggleChartKind() },
                            onModeFilterSelected = { filter -> viewModel.setModeFilter(filter) },
                            onEditTransaction = { tx -> viewModel.openExpenseSheet(txToEdit = tx) },
                            onDeleteTransaction = { tx -> viewModel.deleteExpense(tx) }
                        )

                        PocketTab.SPLITS -> SplitsScreen(
                            state = state,
                            onOpenAddSplit = { viewModel.setSplitSheetVisible(true) },
                            onToggleSettle = { split -> viewModel.toggleSettleSplit(split) },
                            onDeleteSplit = { id -> viewModel.deleteSplit(id) }
                        )

                        PocketTab.SAVINGS -> SavingsJarScreen(
                            state = state,
                            onOpenNewGoal = { viewModel.setGoalSheetVisible(true) },
                            onTopUpGoal = { goal, amt -> viewModel.topUpGoal(goal, amt) },
                            onDeleteGoal = { id -> viewModel.deleteGoal(id) }
                        )

                        PocketTab.ARCHIVE -> PastMonthsScreen(
                            state = state,
                            onExportCsv = triggerCsvExport,
                            onOpenNewMonth = { viewModel.setNewMonthDialogVisible(true) },
                            onDeletePastMonth = { id -> viewModel.deletePastMonth(id) }
                        )
                    }
                }
            }
        }
    }

    // Modal Bottom Sheets & Dialogs
    if (state.showExpenseSheet) {
        ExpenseEntrySheet(
            editingTx = state.editingTransaction,
            initialPresetCategory = state.presetCategory,
            onDismiss = { viewModel.closeExpenseSheet() },
            onSave = { amount, category, mode, note, date ->
                viewModel.saveExpense(amount, category, mode, note, date)
            }
        )
    }

    if (state.showBudgetSheet) {
        BudgetSetupSheet(
            monthlyAllowance = state.monthlyAllowance,
            extraIncomes = state.extraIncomes,
            onDismiss = { viewModel.setBudgetSheetVisible(false) },
            onUpdateAllowance = { amt -> viewModel.updateAllowance(amt) },
            onAddExtraIncome = { amt, src -> viewModel.addExtraIncome(amt, src) },
            onDeleteExtraIncome = { id -> viewModel.deleteExtraIncome(id) }
        )
    }

    if (state.showGoalSheet) {
        NewGoalSheet(
            onDismiss = { viewModel.setGoalSheetVisible(false) },
            onCreateGoal = { name, target, saved -> viewModel.addSavingsGoal(name, target, saved) }
        )
    }

    if (state.showSplitSheet) {
        AddSplitSheet(
            onDismiss = { viewModel.setSplitSheetVisible(false) },
            onCreateSplit = { friend, amount, type, note ->
                viewModel.addSplit(friend, amount, type, note)
            }
        )
    }

    if (state.showNewMonthDialog) {
        NewMonthDialog(
            monthLabel = state.monthLabel,
            totalSpent = state.totalSpent,
            onDismiss = { viewModel.setNewMonthDialogVisible(false) },
            onConfirmReset = { viewModel.archiveAndResetMonth() }
        )
    }

    if (state.showBackupSheet) {
        BackupRestoreSheet(
            onDismiss = { viewModel.setBackupSheetVisible(false) },
            onBackupJson = {
                backupJsonLauncher.launch("PocketMate_Backup_${todayIso()}.json")
            },
            onRestoreJson = {
                restoreJsonLauncher.launch(arrayOf("application/json", "*/*"))
            },
            onExportCsv = triggerCsvExport
        )
    }
}

@Composable
private fun PocketMateTopBar(
    monthLabel: String,
    isDark: Boolean,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onNewMonth: () -> Unit,
    onBackup: () -> Unit,
    onBudgetSetup: () -> Unit,
    onToggleTheme: () -> Unit
) {
    val semantic = LocalPocketMateColors.current
    val spinDegrees by animateFloatAsState(
        targetValue = if (isRefreshing) 360f else 0f,
        animationSpec = tween(durationMillis = 350),
        label = "refreshSpin"
    )

    Surface(
        color = MaterialTheme.colorScheme.background.copy(alpha = 0.97f),
        tonalElevation = 1.dp
    ) {
        Column(modifier = Modifier.statusBarsPadding()) {
            // Row 1: Brand + Saved badge + Utility Icon Buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 8.dp, top = 8.dp, bottom = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(BrandIndigo500, Color(0xFF9333EA))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AccountBalanceWallet,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = semantic.mintContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(semantic.mint)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Saved",
                                style = MaterialTheme.typography.labelSmall,
                                color = semantic.onMintContainer
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    HeaderIconAction(
                        icon = Icons.Rounded.Refresh,
                        contentDescription = stringResource(R.string.cd_refresh_dashboard),
                        testTag = "top_refresh_button",
                        iconModifier = Modifier.rotate(spinDegrees),
                        onClick = onRefresh
                    )
                    HeaderIconAction(
                        icon = Icons.Rounded.Backup,
                        contentDescription = stringResource(R.string.cd_backup_restore),
                        testTag = "top_backup_button",
                        onClick = onBackup
                    )
                    HeaderIconAction(
                        icon = Icons.Rounded.Tune,
                        contentDescription = stringResource(R.string.cd_budget_setup),
                        testTag = "top_budget_button",
                        onClick = onBudgetSetup
                    )
                    HeaderIconAction(
                        icon = if (isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                        contentDescription = stringResource(R.string.cd_toggle_theme),
                        testTag = "top_theme_toggle",
                        iconTint = if (isDark) semantic.warning else MaterialTheme.colorScheme.onSurface,
                        onClick = onToggleTheme
                    )
                }
            }

            // Row 2: Active Month Label + New Month Reset CTA
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 14.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = monthLabel,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Button(
                    onClick = onNewMonth,
                    modifier = Modifier.testTag("top_new_month_button"),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = stringResource(R.string.cd_new_month),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "New Month",
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
        }
    }
}

@Composable
private fun HeaderIconAction(
    icon: ImageVector,
    contentDescription: String,
    testTag: String,
    iconTint: Color = MaterialTheme.colorScheme.onSurface,
    iconModifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag)
    ) {
        Surface(
            modifier = Modifier.size(36.dp),
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = iconTint,
                    modifier = iconModifier.size(18.dp)
                )
            }
        }
    }
}
