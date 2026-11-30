package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Loop
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WaterDrop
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.HealthConnectAvailability
import com.example.domain.DaySlot
import com.example.domain.EveningWorkoutPlan
import com.example.domain.getWeekStartEpochDay
import com.example.ui.ActivitySource
import com.example.ui.StrideUiState
import com.example.ui.components.FrostedGlassCard
import com.example.ui.components.WeeklyScheduleStrip
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.CoralWarm
import com.example.ui.theme.EmeraldVital
import com.example.ui.theme.FrostWhite
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassSurfaceStrong
import com.example.ui.theme.ModalDarkCard
import com.example.ui.theme.SkyCyan
import com.example.ui.theme.SoftSlate
import com.example.ui.theme.tabular
import java.text.NumberFormat
import java.util.Locale

@Composable
fun DashboardScreen(
    uiState: StrideUiState,
    contentPadding: PaddingValues,
    onStartWorkout: (EveningWorkoutPlan) -> Unit,
    onOpenBaselineSheet: (resetMode: Boolean) -> Unit,
    onInspectSplitDay: (DaySlot) -> Unit,
    onOpenProgress: () -> Unit,
    onRequestHealthPermissions: () -> Unit,
    onRefreshHealthConnect: () -> Unit,
    onOpenManualActivityDialog: () -> Unit,
    onDismissManualActivityDialog: () -> Unit,
    onSaveManualActivity: (Long, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = uiState.profile ?: return
    val weekStart = getWeekStartEpochDay(uiState.today)
    val completedDaysThisWeek = uiState.workoutSessions
        .filter { it.dateEpochDay in weekStart..(weekStart + 6) }
        .map { com.example.domain.DateInfo.fromEpochDay(it.dateEpochDay).daySlot }
        .toSet()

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
                top = contentPadding.calculateTopPadding() + 10.dp,
                bottom = contentPadding.calculateBottomPadding() + 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Minimal Weather Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "STRIDE200",
                            style = MaterialTheme.typography.labelLarge.copy(
                                letterSpacing = 1.6.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = SoftSlate
                        )
                        Text(
                            text = uiState.today.formattedFull(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = SoftSlate.copy(alpha = 0.85f)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = GlassSurfaceStrong,
                            border = BorderStroke(1.dp, GlassBorder)
                        ) {
                            Text(
                                text = "Wk ${uiState.programWeek}/52 · B${uiState.blockNumber}",
                                style = MaterialTheme.typography.labelMedium.tabular(),
                                color = FrostWhite,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                        IconButton(
                            onClick = { onOpenBaselineSheet(false) },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(GlassSurfaceStrong)
                                .testTag("dashboard_profile_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = stringResource(R.string.cd_profile_settings),
                                tint = FrostWhite
                            )
                        }
                    }
                }
            }

            // Compact Sample Preview Strip
            if (profile.isSeededPreview) {
                item {
                    FrostedGlassCard(
                        cornerRadius = 18.dp,
                        emphasized = true
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = AmberGlow,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = stringResource(R.string.label_preview_mode),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = FrostWhite
                                )
                            }
                            OutlinedButton(
                                onClick = { onOpenBaselineSheet(true) },
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("reset_personalize_button"),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, AmberGlow.copy(alpha = 0.75f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = FrostWhite)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.RestartAlt,
                                    contentDescription = null,
                                    tint = AmberGlow,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.cta_reset_personalize),
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }
            }

            // Hero Focus Block
            item {
                val todayPlan = uiState.todayPlan
                if (uiState.isWorkoutDay && todayPlan != null) {
                    WorkoutHeroCard(
                        plan = todayPlan,
                        todayCompleted = uiState.todayCompleted,
                        onStartSession = { onStartWorkout(todayPlan) }
                    )
                } else {
                    RestDayHeroCard(
                        uiState = uiState,
                        onInspectNext = { onInspectSplitDay(uiState.countdown.nextSessionDay) }
                    )
                }
            }

            // Daily Activity Strip (Health Connect + Manual Fallback)
            item {
                DailyActivityStrip(
                    uiState = uiState,
                    onRequestHealthPermissions = onRequestHealthPermissions,
                    onRefreshHealthConnect = onRefreshHealthConnect,
                    onOpenManualEntry = onOpenManualActivityDialog
                )
            }

            // Weekly Evening Rhythm Strip
            item {
                FrostedGlassCard(cornerRadius = 22.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Weekly Split",
                            style = MaterialTheme.typography.titleMedium,
                            color = FrostWhite
                        )
                        Text(
                            text = "${uiState.sessionsThisWeek}/4 Sessions",
                            style = MaterialTheme.typography.labelLarge.tabular(),
                            color = EmeraldVital
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    WeeklyScheduleStrip(
                        todaySlot = uiState.today.daySlot,
                        completedDaysThisWeek = completedDaysThisWeek,
                        onTrainingDayTap = onInspectSplitDay
                    )
                }
            }

            // Compound Distance & Goal Strip
            item {
                FrostedGlassCard(
                    cornerRadius = 22.dp,
                    onClick = onOpenProgress,
                    modifier = Modifier.testTag("dashboard_progress_card")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(88.dp)
                            .clip(RoundedCornerShape(14.dp))
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_twilight_track_1796042187096),
                            contentDescription = stringResource(R.string.cd_twilight_track_banner),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Transparent, Color(0xCC090D16))
                                    )
                                )
                        )
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column {
                                Text(
                                    text = "200m Compound Total",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SoftSlate
                                )
                                Text(
                                    text = "${String.format(Locale.US, "%.2f", uiState.totalCompoundDistanceMeters / 1000.0)} km",
                                    style = MaterialTheme.typography.headlineLarge.tabular(),
                                    color = FrostWhite
                                )
                            }
                            Text(
                                text = "${uiState.totalCompoundLaps} laps",
                                style = MaterialTheme.typography.titleMedium.tabular(),
                                color = AmberGlow
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        CompactMetric("Current", "${String.format(Locale.US, "%.1f", profile.currentWeightKg)} kg")
                        CompactMetric("1-Yr Goal", "${String.format(Locale.US, "%.1f", profile.targetWeightKg)} kg")
                        CompactMetric("BMI", String.format(Locale.US, "%.1f", uiState.bmi.value))
                    }
                }
            }
        }
    }

    if (uiState.showActivityDialog) {
        ManualActivityDialog(
            initialSteps = uiState.dailyActivity.steps,
            initialActiveKcal = uiState.dailyActivity.activeCaloriesKcal,
            onDismiss = onDismissManualActivityDialog,
            onSave = onSaveManualActivity
        )
    }
}

@Composable
private fun WorkoutHeroCard(
    plan: EveningWorkoutPlan,
    todayCompleted: Boolean,
    onStartSession: () -> Unit
) {
    FrostedGlassCard(
        cornerRadius = 26.dp,
        emphasized = true
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = if (todayCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.Bolt,
                contentDescription = null,
                tint = if (todayCompleted) EmeraldVital else AmberGlow,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = if (todayCompleted) "Session Logged" else "Evening Ready",
                style = MaterialTheme.typography.labelLarge,
                color = if (todayCompleted) EmeraldVital else AmberGlow
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = plan.splitType.shortTitle,
            style = MaterialTheme.typography.displayMedium,
            color = FrostWhite
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = plan.splitType.focusTag,
            style = MaterialTheme.typography.bodyMedium,
            color = SoftSlate
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            HeroStatChip(
                icon = Icons.Rounded.LocalFireDepartment,
                value = "${plan.estimatedCalories} kcal",
                label = "Target Burn",
                modifier = Modifier.weight(1f)
            )
            HeroStatChip(
                icon = Icons.Rounded.Loop,
                value = "${plan.targetLaps} laps",
                label = "${String.format(Locale.US, "%.1f", plan.targetDistanceMeters / 1000.0)} km",
                modifier = Modifier.weight(1f)
            )
            HeroStatChip(
                icon = Icons.Rounded.Schedule,
                value = "${plan.totalDurationMinutes} min",
                label = "Duration",
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onStartSession,
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 54.dp)
                .testTag("start_session_button"),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AmberGlow,
                contentColor = Color(0xFF1A1000)
            )
        ) {
            Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.cta_start),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        }
    }
}

@Composable
private fun RestDayHeroCard(
    uiState: StrideUiState,
    onInspectNext: () -> Unit
) {
    val countdown = uiState.countdown
    val guidance = uiState.restGuidance
    var expanded by remember { mutableStateOf(false) }

    FrostedGlassCard(
        cornerRadius = 26.dp,
        emphasized = true,
        onClick = { expanded = !expanded }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.WaterDrop,
                    contentDescription = null,
                    tint = SkyCyan,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Recovery Mode",
                    style = MaterialTheme.typography.labelLarge,
                    color = SkyCyan
                )
            }
            Icon(
                imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = "Expand recovery targets",
                tint = SoftSlate
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.status_rest_day),
            style = MaterialTheme.typography.displayMedium,
            color = FrostWhite
        )
        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Next Workout",
            style = MaterialTheme.typography.labelMedium,
            color = SoftSlate
        )
        Text(
            text = "${countdown.days}d ${countdown.hours}h ${countdown.minutes}m",
            style = MaterialTheme.typography.displayLarge.tabular(),
            color = FrostWhite
        )
        Text(
            text = countdown.nextSessionTitle,
            style = MaterialTheme.typography.bodyMedium,
            color = SkyCyan
        )

        AnimatedVisibility(visible = expanded) {
            Column(modifier = Modifier.padding(top = 14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HeroStatChip(
                        icon = Icons.Rounded.WaterDrop,
                        value = "${String.format(Locale.US, "%.1f", guidance.hydrationLiters)} L",
                        label = "Water Target",
                        modifier = Modifier.weight(1f)
                    )
                    HeroStatChip(
                        icon = Icons.Rounded.DirectionsWalk,
                        value = NumberFormat.getIntegerInstance(Locale.US).format(guidance.stepTarget),
                        label = "Step Target",
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                TextButton(
                    onClick = onInspectNext,
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text("Preview Next Split", color = SkyCyan)
                }
            }
        }
    }
}

@Composable
private fun DailyActivityStrip(
    uiState: StrideUiState,
    onRequestHealthPermissions: () -> Unit,
    onRefreshHealthConnect: () -> Unit,
    onOpenManualEntry: () -> Unit
) {
    val activity = uiState.dailyActivity
    var expanded by remember { mutableStateOf(false) }
    val numFormat = remember { NumberFormat.getIntegerInstance(Locale.US) }

    val sourceLabel = when (activity.source) {
        ActivitySource.HEALTH_CONNECT -> "Health Connect"
        ActivitySource.MANUAL_FALLBACK -> "Manual Log"
        ActivitySource.PREVIEW_SAMPLE -> "Sample Sync"
        ActivitySource.NOT_CONNECTED -> if (activity.healthConnectAvailability == HealthConnectAvailability.AVAILABLE) {
            "Sync Ready"
        } else {
            "Manual Mode"
        }
    }

    FrostedGlassCard(
        cornerRadius = 22.dp,
        onClick = { expanded = !expanded },
        modifier = Modifier.testTag("daily_activity_strip")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Daily Activity",
                    style = MaterialTheme.typography.titleMedium,
                    color = FrostWhite
                )
                Text(
                    text = sourceLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = when (activity.source) {
                        ActivitySource.HEALTH_CONNECT -> EmeraldVital
                        ActivitySource.MANUAL_FALLBACK -> SkyCyan
                        else -> SoftSlate
                    }
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (activity.healthConnectAvailability == HealthConnectAvailability.AVAILABLE && !activity.hasHealthPermissions) {
                    OutlinedButton(
                        onClick = onRequestHealthPermissions,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("connect_health_button"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, EmeraldVital.copy(alpha = 0.7f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = FrostWhite)
                    ) {
                        Text("Connect", style = MaterialTheme.typography.labelLarge)
                    }
                } else if (activity.healthConnectAvailability == HealthConnectAvailability.AVAILABLE && activity.hasHealthPermissions) {
                    IconButton(
                        onClick = onRefreshHealthConnect,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("refresh_health_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Sync Health Connect",
                            tint = EmeraldVital
                        )
                    }
                }

                IconButton(
                    onClick = onOpenManualEntry,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("manual_activity_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Manual activity entry",
                        tint = SoftSlate
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            HeroStatChip(
                icon = Icons.Rounded.DirectionsWalk,
                value = numFormat.format(activity.steps),
                label = "Steps Today",
                modifier = Modifier.weight(1f)
            )
            HeroStatChip(
                icon = Icons.Rounded.LocalFireDepartment,
                value = "${activity.activeCaloriesKcal} kcal",
                label = "Active Burn",
                modifier = Modifier.weight(1f)
            )
        }

        AnimatedVisibility(visible = expanded) {
            Column(modifier = Modifier.padding(top = 10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HeroStatChip(
                        icon = Icons.Rounded.Bolt,
                        value = if (activity.totalCaloriesKcal > 0) "${activity.totalCaloriesKcal} kcal" else "--",
                        label = "Total Burn",
                        modifier = Modifier.weight(1f)
                    )
                    HeroStatChip(
                        icon = Icons.Rounded.Favorite,
                        value = activity.heartRateBpm?.let { "$it bpm" } ?: "--",
                        label = "Heart Rate",
                        tint = CoralWarm,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun ManualActivityDialog(
    initialSteps: Long,
    initialActiveKcal: Int,
    onDismiss: () -> Unit,
    onSave: (Long, Int) -> Unit
) {
    var stepsText by remember { mutableStateOf(if (initialSteps > 0) initialSteps.toString() else "") }
    var kcalText by remember { mutableStateOf(if (initialActiveKcal > 0) initialActiveKcal.toString() else "") }

    val parsedSteps = stepsText.toLongOrNull()
    val parsedKcal = kcalText.toIntOrNull()
    val valid = parsedSteps != null && parsedSteps in 0L..100_000L &&
        parsedKcal != null && parsedKcal in 0..10_000

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ModalDarkCard,
        title = {
            Text(
                text = "Manual Activity",
                style = MaterialTheme.typography.headlineMedium,
                color = FrostWhite
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = stepsText,
                    onValueChange = { stepsText = it },
                    label = { Text("Steps Today") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("manual_steps_input"),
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
                    value = kcalText,
                    onValueChange = { kcalText = it },
                    label = { Text("Active Calories (kcal)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("manual_kcal_input"),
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
                onClick = { if (parsedSteps != null && parsedKcal != null) onSave(parsedSteps, parsedKcal) },
                enabled = valid,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AmberGlow,
                    contentColor = Color(0xFF1A1000)
                ),
                modifier = Modifier.testTag("manual_activity_save_button")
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

@Composable
private fun HeroStatChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    tint: Color = SoftSlate
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = Color.White.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.tabular(),
                color = FrostWhite
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = SoftSlate
            )
        }
    }
}

@Composable
private fun CompactMetric(
    label: String,
    value: String
) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = SoftSlate
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.tabular(),
            color = FrostWhite
        )
    }
}
