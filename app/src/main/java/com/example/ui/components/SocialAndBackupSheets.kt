package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.TableView
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ui.model.formatInr
import com.example.ui.theme.LocalPocketMateColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewGoalSheet(
    onDismiss: () -> Unit,
    onCreateGoal: (name: String, target: Double, saved: Double) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val semantic = LocalPocketMateColors.current

    var name by remember { mutableStateOf("") }
    var targetText by remember { mutableStateOf("") }
    var initialSavedText by remember { mutableStateOf("0") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Create Savings Jar Goal",
                    style = MaterialTheme.typography.titleLarge
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close")
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = { if (it.length <= 35) name = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("goal_name_input"),
                label = { Text("What are you saving for?") },
                placeholder = { Text("e.g., Sony Headphones, Goa Trip") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = targetText,
                    onValueChange = { if (it.all(Char::isDigit)) targetText = it },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("goal_target_input"),
                    label = { Text("Target (₹)") },
                    placeholder = { Text("2000") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp)
                )

                OutlinedTextField(
                    value = initialSavedText,
                    onValueChange = { if (it.all(Char::isDigit)) initialSavedText = it },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("goal_saved_input"),
                    label = { Text("Initial Deposit (₹)") },
                    placeholder = { Text("0") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp)
                )
            }

            val parsedTarget = targetText.toDoubleOrNull() ?: 0.0
            val parsedSaved = initialSavedText.toDoubleOrNull() ?: 0.0

            Button(
                onClick = {
                    if (name.isNotBlank() && parsedTarget >= 10.0) {
                        onCreateGoal(name, parsedTarget, parsedSaved)
                    }
                },
                enabled = name.isNotBlank() && parsedTarget >= 10.0,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("create_goal_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = semantic.mint,
                    contentColor = semantic.onMint
                )
            ) {
                Text("Start Savings Jar", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddSplitSheet(
    onDismiss: () -> Unit,
    onCreateSplit: (friend: String, amount: Double, type: String, note: String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val semantic = LocalPocketMateColors.current

    var splitType by remember { mutableStateOf("LENT") }
    var friendName by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var noteText by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Track Friend Split",
                    style = MaterialTheme.typography.titleLarge
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val options = listOf(
                    "LENT" to "💸 I Lent (They owe me)",
                    "BORROWED" to "🙏 I Borrowed (I owe)"
                )
                options.forEach { (key, label) ->
                    val selected = splitType == key
                    val activeBg = if (key == "LENT") semantic.mintContainer else semantic.dangerContainer
                    val activeBorder = if (key == "LENT") semantic.mint else semantic.danger
                    val activeText = if (key == "LENT") semantic.onMintContainer else semantic.onDangerContainer

                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("split_type_${key.lowercase()}")
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { splitType = key },
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) activeBg else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) activeBorder else MaterialTheme.colorScheme.outline
                        )
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) activeText else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = friendName,
                    onValueChange = { if (it.length <= 25) friendName = it },
                    modifier = Modifier
                        .weight(1.2f)
                        .testTag("split_friend_input"),
                    label = { Text("Friend's Name") },
                    placeholder = { Text("e.g., Rohan") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { if (it.all(Char::isDigit)) amountText = it },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("split_amount_input"),
                    label = { Text("Amount (₹)") },
                    placeholder = { Text("120") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp)
                )
            }

            OutlinedTextField(
                value = noteText,
                onValueChange = { if (it.length <= 40) noteText = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("split_note_input"),
                label = { Text("What was it for?") },
                placeholder = { Text("e.g., Canteen Maggi & Cold Coffee") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp)
            )

            val parsedAmt = amountText.toDoubleOrNull() ?: 0.0
            Button(
                onClick = {
                    if (friendName.isNotBlank() && parsedAmt > 0.0) {
                        onCreateSplit(friendName, parsedAmt, splitType, noteText)
                    }
                },
                enabled = friendName.isNotBlank() && parsedAmt > 0.0,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_split_button"),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Save Split Entry", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
fun NewMonthDialog(
    monthLabel: String,
    totalSpent: Double,
    onDismiss: () -> Unit,
    onConfirmReset: () -> Unit
) {
    val semantic = LocalPocketMateColors.current
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(semantic.warningContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.CalendarMonth,
                    contentDescription = null,
                    tint = semantic.warning,
                    modifier = Modifier.size(26.dp)
                )
            }
        },
        title = {
            Text(
                text = "Start a New Month?",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Text(
                text = "This will archive $monthLabel (${formatInr(totalSpent)} spent) into your Past Months tab and reset your current spending to ₹0 for the fresh month.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirmReset,
                modifier = Modifier.testTag("confirm_new_month_button"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Yes, Reset Month")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackupRestoreSheet(
    onDismiss: () -> Unit,
    onBackupJson: () -> Unit,
    onRestoreJson: () -> Unit,
    onExportCsv: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val semantic = LocalPocketMateColors.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Backup & Restore Data",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "Save or restore your pocket money records anytime",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close")
                }
            }

            BackupActionRow(
                icon = Icons.Rounded.CloudDownload,
                iconBg = MaterialTheme.colorScheme.primary,
                containerBg = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                title = "Backup Data (.JSON)",
                subtitle = "Saves all expenses, splits, goals & history to a file",
                testTag = "backup_json_button",
                onClick = onBackupJson
            )

            BackupActionRow(
                icon = Icons.Rounded.CloudUpload,
                iconBg = semantic.mint,
                containerBg = semantic.mintContainer.copy(alpha = 0.55f),
                borderColor = semantic.mint.copy(alpha = 0.35f),
                title = "Restore Data (.JSON)",
                subtitle = "Pick a PocketMate backup file from your device",
                testTag = "restore_json_button",
                onClick = onRestoreJson
            )

            BackupActionRow(
                icon = Icons.Rounded.TableView,
                iconBg = MaterialTheme.colorScheme.onSurfaceVariant,
                containerBg = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                borderColor = MaterialTheme.colorScheme.outline,
                title = "Export Expenses (.CSV)",
                subtitle = "Open in Excel or Google Sheets",
                testTag = "export_csv_button",
                onClick = onExportCsv
            )
        }
    }
}

@Composable
private fun BackupActionRow(
    icon: ImageVector,
    iconBg: Color,
    containerBg: Color,
    borderColor: Color,
    title: String,
    subtitle: String,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .testTag(testTag)
            .clip(RoundedCornerShape(18.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        color = containerBg,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
