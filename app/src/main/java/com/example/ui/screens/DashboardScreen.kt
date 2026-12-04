package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.TransactionEntity
import com.example.ui.components.CategoryChartCard
import com.example.ui.model.PocketMateCatalog
import com.example.ui.model.formatInr
import com.example.ui.theme.LocalPocketMateColors
import com.example.ui.viewmodel.ModeFilter
import com.example.ui.viewmodel.PocketMateUiState
import kotlin.math.abs

@Composable
fun DashboardScreen(
    state: PocketMateUiState,
    onOpenBudgetSetup: () -> Unit,
    onQuickCategoryTap: (String) -> Unit,
    onToggleChartKind: () -> Unit,
    onModeFilterSelected: (ModeFilter) -> Unit,
    onEditTransaction: (TransactionEntity) -> Unit,
    onDeleteTransaction: (TransactionEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 80% Budget Warning Banner
            if (state.totalPool > 0 && state.spentPercent >= 80) {
                item(key = "warning_banner") {
                    AnimatedVisibility(visible = true) {
                        BudgetWarningBanner(
                            spentPercent = state.spentPercent,
                            remaining = state.remainingBalance,
                            daysLeft = state.daysLeftInMonth,
                            dailySafe = state.dailySafeToSpend
                        )
                    }
                }
            }

            // Hero Smart Balance Card
            item(key = "hero_balance") {
                HeroBalanceCard(
                    state = state,
                    onAddMoneyClick = onOpenBudgetSetup
                )
            }

            // Quick Log Expense 3-Button Strip
            item(key = "quick_strip") {
                QuickLogCategoryStrip(onQuickCategoryTap = onQuickCategoryTap)
            }

            // Category Analytics Chart
            item(key = "category_chart") {
                CategoryChartCard(
                    slices = state.categorySlices,
                    totalSpent = state.totalSpent,
                    chartKind = state.chartKind,
                    onToggleChartKind = onToggleChartKind
                )
            }

            // Transactions Section Header + Filter Pills
            item(key = "transactions_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Transactions",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Row(
                            modifier = Modifier.padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            ModeFilter.entries.forEach { filter ->
                                val selected = state.modeFilter == filter
                                Surface(
                                    modifier = Modifier
                                        .testTag("filter_${filter.name.lowercase()}")
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onModeFilterSelected(filter) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) MaterialTheme.colorScheme.surface else Color.Transparent,
                                    tonalElevation = if (selected) 2.dp else 0.dp
                                ) {
                                    Text(
                                        text = filter.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                                        color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (state.filteredTransactions.isEmpty()) {
                item(key = "empty_txs") {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp, horizontal = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = "💸", style = MaterialTheme.typography.headlineSmall)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "No expenses found",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Tap the + button below to log your chai, metro, or canteen spend!",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(
                    items = state.filteredTransactions,
                    key = { it.id }
                ) { tx ->
                    TransactionItemCard(
                        tx = tx,
                        onEdit = { onEditTransaction(tx) },
                        onDelete = { onDeleteTransaction(tx) }
                    )
                }
            }
        }
    }
}

@Composable
private fun BudgetWarningBanner(
    spentPercent: Int,
    remaining: Double,
    daysLeft: Int,
    dailySafe: Double
) {
    val semantic = LocalPocketMateColors.current
    val isExceeded = spentPercent >= 100
    val containerColor = if (isExceeded) semantic.dangerContainer else semantic.warningContainer
    val borderColor = if (isExceeded) semantic.danger.copy(alpha = 0.45f) else semantic.warning.copy(alpha = 0.5f)
    val iconBg = if (isExceeded) semantic.danger else semantic.warning
    val textColor = if (isExceeded) semantic.onDangerContainer else semantic.onWarningContainer

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("budget_warning_banner"),
        shape = RoundedCornerShape(18.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.WarningAmber,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isExceeded) {
                        "Budget Exceeded! ($spentPercent% used)"
                    } else {
                        "Heads up! $spentPercent% of Budget Used"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    color = textColor
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (remaining > 0) {
                        "Only ${formatInr(remaining)} left for the next $daysLeft days. Keep daily spending under ${formatInr(dailySafe)}!"
                    } else {
                        "You've crossed your monthly budget by ${formatInr(abs(remaining))}. Pause non-essential outings!"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = textColor.copy(alpha = 0.9f)
                )
            }
        }
    }
}

@Composable
private fun HeroBalanceCard(
    state: PocketMateUiState,
    onAddMoneyClick: () -> Unit
) {
    val semantic = LocalPocketMateColors.current
    val clampedPct = state.spentPercent.coerceIn(0, 100)
    val animatedProgress by animateFloatAsState(
        targetValue = clampedPct / 100f,
        animationSpec = tween(durationMillis = 500),
        label = "budgetProgress"
    )
    val progressColor = when {
        state.spentPercent >= 90 -> Color(0xFFFB7185)
        state.spentPercent >= 80 -> Color(0xFFFBBF24)
        else -> Color(0xFF34D399)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(semantic.heroStart, semantic.heroMid, semantic.heroEnd)
                )
            )
    ) {
        // Subtle ambient glow circles
        Canvas(modifier = Modifier.matchParentSize()) {
            drawCircle(
                color = Color.White.copy(alpha = 0.07f),
                radius = 90.dp.toPx(),
                center = Offset(size.width - 12.dp.toPx(), 12.dp.toPx())
            )
            drawCircle(
                color = Color(0xFF34D399).copy(alpha = 0.12f),
                radius = 74.dp.toPx(),
                center = Offset(20.dp.toPx(), size.height - 10.dp.toPx())
            )
        }

        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "REMAINING BALANCE",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFFC7D2FE)
                )

                Surface(
                    modifier = Modifier
                        .testTag("hero_add_money_button")
                        .clip(RoundedCornerShape(50))
                        .clickable { onAddMoneyClick() },
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.16f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Add Money",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = formatInr(state.remainingBalance),
                    style = MaterialTheme.typography.displaySmall,
                    color = Color.White,
                    modifier = Modifier.testTag("stat_remaining_balance")
                )
                Text(
                    text = "of ${formatInr(state.totalPool)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFC7D2FE),
                    modifier = Modifier.padding(bottom = 5.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Progress Track
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.16f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress)
                        .height(10.dp)
                        .clip(CircleShape)
                        .background(progressColor)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Two Key Metrics: Total Spent & Daily Safe-to-Spend
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White.copy(alpha = 0.11f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.TrendingDown,
                                contentDescription = null,
                                tint = Color(0xFFFDA4AF),
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "Total Spent",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFFC7D2FE)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = formatInr(state.totalSpent),
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            modifier = Modifier.testTag("stat_total_spent")
                        )
                        Text(
                            text = "${state.spentPercent}% of monthly pool",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFC7D2FE).copy(alpha = 0.85f)
                        )
                    }
                }

                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, Color(0xFF6EE7B7).copy(alpha = 0.35f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                tint = Color(0xFF6EE7B7),
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "Safe-to-Spend",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFFA7F3D0)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = formatInr(state.dailySafeToSpend),
                                style = MaterialTheme.typography.titleLarge,
                                color = Color(0xFF6EE7B7),
                                modifier = Modifier.testTag("stat_daily_safe")
                            )
                            Text(
                                text = "/day",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.8f),
                                modifier = Modifier.padding(bottom = 2.dp, start = 2.dp)
                            )
                        }
                        val dayLabel = if (state.daysLeftInMonth == 1) "day" else "days"
                        Text(
                            text = "For ${state.daysLeftInMonth} $dayLabel left",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFE0E7FF)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickLogCategoryStrip(
    onQuickCategoryTap: (String) -> Unit
) {
    val semantic = LocalPocketMateColors.current
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "QUICK LOG EXPENSE",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Tap category",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }

        val quickItems = listOf(
            Triple("Food & Canteen", "🍔", "Canteen"),
            Triple("Bus/Auto/Metro", "🚇", "Commute"),
            Triple("Outings", "🎬", "Outings")
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            quickItems.forEach { (catId, emoji, label) ->
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("quick_cat_${label.lowercase()}")
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { onQuickCategoryTap(catId) },
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, semantic.cardBorder),
                    tonalElevation = 1.dp
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = emoji, style = MaterialTheme.typography.titleLarge)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TransactionItemCard(
    tx: TransactionEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val semantic = LocalPocketMateColors.current
    val cat = PocketMateCatalog.CATEGORY_MAP[tx.category]
    val emoji = cat?.emoji ?: "🎒"
    val catLabel = cat?.label ?: tx.category
    val isUpi = tx.mode.equals("UPI", ignoreCase = true)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("transaction_item_${tx.id}"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, semantic.cardBorder),
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Text(text = emoji, style = MaterialTheme.typography.titleLarge)
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tx.note.ifBlank { catLabel },
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "$catLabel • ${tx.date}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "-${formatInr(tx.amount)}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(3.dp))
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (isUpi) semantic.upiBadgeBg else semantic.mintContainer
                ) {
                    Text(
                        text = if (isUpi) "UPI" else "CASH",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isUpi) semantic.upiBadgeText else semantic.onMintContainer,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            IconButton(
                onClick = onEdit,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("edit_tx_${tx.id}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = stringResource(R.string.cd_edit_expense),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(19.dp)
                )
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("delete_tx_${tx.id}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = stringResource(R.string.cd_delete_expense),
                    tint = semantic.danger,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
