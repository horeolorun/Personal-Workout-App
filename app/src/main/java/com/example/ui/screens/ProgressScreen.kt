package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Loop
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.DateInfo
import com.example.ui.StrideUiState
import com.example.ui.components.FrostedGlassCard
import com.example.ui.components.WeightTrendChart
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.EmeraldVital
import com.example.ui.theme.FrostWhite
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.ModalDarkCard
import com.example.ui.theme.SkyCyan
import com.example.ui.theme.SoftSlate
import com.example.ui.theme.tabular
import java.util.Locale

@Composable
fun ProgressScreen(
    uiState: StrideUiState,
    contentPadding: PaddingValues,
    onOpenWeighInDialog: () -> Unit,
    onDismissWeighInDialog: () -> Unit,
    onLogWeight: (Double, String) -> Unit,
    onDeleteWeightLog: (Long) -> Unit,
    onExportBackupClick: () -> Unit,
    onImportBackupClick: () -> Unit,
    onResetAndPersonalizeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = uiState.profile ?: return
    val weightChangeKg = profile.currentWeightKg - profile.startWeightKg
    val totalKm = uiState.totalCompoundDistanceMeters / 1000.0
    var showWeightLogs by remember { mutableStateOf(false) }
    var showSessions by remember { mutableStateOf(true) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = contentPadding.calculateTopPadding() + 12.dp,
                bottom = contentPadding.calculateBottomPadding() + 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "1-Year Progress",
                            style = MaterialTheme.typography.displayMedium,
                            color = FrostWhite
                        )
                        Text(
                            text = "Wk ${uiState.programWeek}/52 · Goal ${String.format(Locale.US, "%.1f", profile.targetWeightKg)} kg",
                            style = MaterialTheme.typography.bodyMedium.tabular(),
                            color = SoftSlate
                        )
                    }
                    Button(
                        onClick = onOpenWeighInDialog,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("log_weight_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AmberGlow,
                            contentColor = Color(0xFF1A1000)
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Weigh-In",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }

            // Minimalist Weight Trend Chart
            item {
                FrostedGlassCard(cornerRadius = 24.dp, emphasized = true) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Weight Trend",
                                style = MaterialTheme.typography.titleMedium,
                                color = FrostWhite
                            )
                            Text(
                                text = "Actual vs 52-week target",
                                style = MaterialTheme.typography.labelMedium,
                                color = SoftSlate
                            )
                        }
                        val deltaSign = if (weightChangeKg <= 0) "" else "+"
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (weightChangeKg <= 0) EmeraldVital.copy(alpha = 0.2f) else AmberGlow.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = "$deltaSign${String.format(Locale.US, "%.1f", weightChangeKg)} kg",
                                style = MaterialTheme.typography.labelLarge.tabular(),
                                color = if (weightChangeKg <= 0) EmeraldVital else AmberGlow,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    WeightTrendChart(
                        startWeightKg = profile.startWeightKg,
                        targetWeightKg = profile.targetWeightKg,
                        startEpochDay = profile.startDateEpochDay,
                        weightLogs = uiState.weightLogs
                    )
                }
            }

            // Compound Distance & 4/4 Streak
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FrostedGlassCard(
                        cornerRadius = 22.dp,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Loop,
                            contentDescription = null,
                            tint = AmberGlow,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "${String.format(Locale.US, "%.2f", totalKm)} km",
                            style = MaterialTheme.typography.headlineLarge.tabular(),
                            color = FrostWhite
                        )
                        Text(
                            text = "${uiState.totalCompoundLaps} laps",
                            style = MaterialTheme.typography.labelMedium.tabular(),
                            color = SoftSlate
                        )
                    }

                    FrostedGlassCard(
                        cornerRadius = 22.dp,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalFireDepartment,
                            contentDescription = null,
                            tint = EmeraldVital,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "${uiState.sessionsThisWeek}/4",
                            style = MaterialTheme.typography.headlineLarge.tabular(),
                            color = FrostWhite
                        )
                        Text(
                            text = "${uiState.weeklyStreakCount} wk streak",
                            style = MaterialTheme.typography.labelMedium.tabular(),
                            color = SoftSlate
                        )
                    }
                }
            }

            // Weigh-In History (Progressive Disclosure)
            item {
                FrostedGlassCard(
                    cornerRadius = 22.dp,
                    onClick = { showWeightLogs = !showWeightLogs }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Weigh-Ins (${uiState.weightLogs.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = FrostWhite
                        )
                        Icon(
                            imageVector = if (showWeightLogs) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = "Toggle weigh-in list",
                            tint = SoftSlate
                        )
                    }

                    AnimatedVisibility(visible = showWeightLogs) {
                        Column(modifier = Modifier.padding(top = 8.dp)) {
                            uiState.weightLogs.sortedByDescending { it.dateEpochDay }.take(8).forEach { log ->
                                val dateStr = DateInfo.fromEpochDay(log.dateEpochDay).formattedShort()
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${String.format(Locale.US, "%.1f", log.weightKg)} kg",
                                            style = MaterialTheme.typography.titleMedium.tabular(),
                                            color = FrostWhite
                                        )
                                        Text(
                                            text = if (log.note.isNotBlank()) "$dateStr · ${log.note}" else dateStr,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = SoftSlate
                                        )
                                    }
                                    if (uiState.weightLogs.size > 1) {
                                        IconButton(
                                            onClick = { onDeleteWeightLog(log.id) },
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.DeleteOutline,
                                                contentDescription = "Delete weigh-in",
                                                tint = SoftSlate
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Session History (Progressive Disclosure)
            item {
                FrostedGlassCard(
                    cornerRadius = 22.dp,
                    onClick = { showSessions = !showSessions }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Sessions (${uiState.workoutSessions.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = FrostWhite
                        )
                        Icon(
                            imageVector = if (showSessions) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = "Toggle session history",
                            tint = SoftSlate
                        )
                    }

                    AnimatedVisibility(visible = showSessions) {
                        Column(
                            modifier = Modifier.padding(top = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (uiState.workoutSessions.isEmpty()) {
                                Text(
                                    text = "No sessions logged yet.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SoftSlate
                                )
                            } else {
                                uiState.workoutSessions.take(10).forEach { session ->
                                    val dateLabel = DateInfo.fromEpochDay(session.dateEpochDay).formattedShort()
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = session.workoutTitle,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = FrostWhite
                                            )
                                            Text(
                                                text = "$dateLabel · Wk ${session.weekNumber} · ${session.durationMinutes} min",
                                                style = MaterialTheme.typography.labelMedium.tabular(),
                                                color = SoftSlate
                                            )
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                text = "${session.lapsCompleted} laps",
                                                style = MaterialTheme.typography.labelLarge.tabular(),
                                                color = AmberGlow
                                            )
                                            Text(
                                                text = "${session.estimatedCalories} kcal",
                                                style = MaterialTheme.typography.labelMedium.tabular(),
                                                color = EmeraldVital
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Local Backup & Reset
            item {
                FrostedGlassCard(cornerRadius = 22.dp) {
                    Text(
                        text = "JSON Backup & Reset",
                        style = MaterialTheme.typography.titleMedium,
                        color = FrostWhite
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onExportBackupClick,
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("export_json_button"),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, GlassBorder),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = FrostWhite)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Upload,
                                contentDescription = null,
                                tint = SkyCyan,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Export")
                        }

                        OutlinedButton(
                            onClick = onImportBackupClick,
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("import_json_button"),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, GlassBorder),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = FrostWhite)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Download,
                                contentDescription = null,
                                tint = EmeraldVital,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Import")
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = onResetAndPersonalizeClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("progress_reset_personalize_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, AmberGlow.copy(alpha = 0.6f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = FrostWhite)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.RestartAlt,
                            contentDescription = null,
                            tint = AmberGlow,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.cta_reset_personalize))
                    }
                }
            }
        }
    }

    if (uiState.showWeighInDialog) {
        WeighInDialog(
            defaultWeightKg = profile.currentWeightKg,
            onDismiss = onDismissWeighInDialog,
            onSave = onLogWeight
        )
    }
}

@Composable
private fun WeighInDialog(
    defaultWeightKg: Double,
    onDismiss: () -> Unit,
    onSave: (Double, String) -> Unit
) {
    var weightText by remember { mutableStateOf(String.format(Locale.US, "%.1f", defaultWeightKg)) }
    var noteText by remember { mutableStateOf("") }
    val parsedWeight = weightText.toDoubleOrNull()
    val isValid = parsedWeight != null && parsedWeight in 30.0..300.0

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ModalDarkCard,
        title = {
            Text(
                text = "Log Weigh-In",
                style = MaterialTheme.typography.headlineMedium,
                color = FrostWhite
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = weightText,
                    onValueChange = { weightText = it },
                    label = { Text("Weight (kg)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    isError = !isValid,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("weigh_in_weight_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AmberGlow,
                        unfocusedBorderColor = GlassBorder,
                        focusedTextColor = FrostWhite,
                        unfocusedTextColor = FrostWhite,
                        focusedLabelColor = AmberGlow,
                        unfocusedLabelColor = SoftSlate
                    )
                )
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text("Note (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AmberGlow,
                        unfocusedBorderColor = GlassBorder,
                        focusedTextColor = FrostWhite,
                        unfocusedTextColor = FrostWhite,
                        focusedLabelColor = AmberGlow,
                        unfocusedLabelColor = SoftSlate
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (parsedWeight != null) onSave(parsedWeight, noteText) },
                enabled = isValid,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AmberGlow,
                    contentColor = Color(0xFF1A1000)
                ),
                modifier = Modifier.testTag("weigh_in_save_button")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = SoftSlate)
            }
        }
    )
}
