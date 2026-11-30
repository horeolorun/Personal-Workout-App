package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Loop
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.WorkoutStepCategory
import com.example.ui.PlayerState
import com.example.ui.components.FrostedGlassCard
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.EmeraldVital
import com.example.ui.theme.FrostWhite
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassSurfaceStrong
import com.example.ui.theme.ModalDarkCard
import com.example.ui.theme.SkyCyan
import com.example.ui.theme.SoftSlate
import com.example.ui.theme.tabular
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun WorkoutPlayerScreen(
    playerState: PlayerState,
    onTogglePlayPause: () -> Unit,
    onToggleSoundCue: () -> Unit,
    onNextStep: () -> Unit,
    onPreviousStep: () -> Unit,
    onAddSeconds: (Int) -> Unit,
    onIncrementLap: () -> Unit,
    onDecrementLap: () -> Unit,
    onFinishToSummary: () -> Unit,
    onSaveAndClose: () -> Unit,
    onDiscardAndClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showDiscardDialog by remember { mutableStateOf(false) }

    BackHandler {
        if (playerState.isSummaryVisible) {
            onDiscardAndClose()
        } else {
            showDiscardDialog = true
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        if (playerState.isSummaryVisible) {
            WorkoutSummaryContent(
                playerState = playerState,
                onSaveAndClose = onSaveAndClose,
                onDiscardAndClose = onDiscardAndClose
            )
        } else {
            val step = playerState.currentStep
            val isLapStep = step?.category == WorkoutStepCategory.COMPOUND_LAPS
            val isRestStep = step?.category == WorkoutStepCategory.REST

            val ringColor = when (step?.category) {
                WorkoutStepCategory.COMPOUND_LAPS -> AmberGlow
                WorkoutStepCategory.REST -> SkyCyan
                WorkoutStepCategory.MOBILITY -> EmeraldVital
                else -> FrostWhite
            }

            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Top Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = { showDiscardDialog = true },
                        shape = RoundedCornerShape(50),
                        color = GlassSurfaceStrong,
                        border = BorderStroke(1.dp, GlassBorder),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("player_close_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.cd_close_player),
                                tint = FrostWhite,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "End Session",
                                style = MaterialTheme.typography.labelMedium,
                                color = FrostWhite
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = playerState.plan.splitType.shortTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = FrostWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Step ${playerState.currentStepIndex + 1}/${playerState.plan.steps.size} · Wk ${playerState.plan.weekNumber}",
                            style = MaterialTheme.typography.labelMedium.tabular(),
                            color = SoftSlate
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onToggleSoundCue,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("player_sound_toggle")
                        ) {
                            Icon(
                                imageVector = if (playerState.soundCueEnabled) {
                                    Icons.AutoMirrored.Rounded.VolumeUp
                                } else {
                                    Icons.AutoMirrored.Rounded.VolumeOff
                                },
                                contentDescription = stringResource(R.string.cd_toggle_sound),
                                tint = if (playerState.soundCueEnabled) AmberGlow else SoftSlate
                            )
                        }
                        IconButton(
                            onClick = onFinishToSummary,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("player_finish_early_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Flag,
                                contentDescription = "Finish session",
                                tint = AmberGlow
                            )
                        }
                    }
                }

                LinearProgressIndicator(
                    progress = { playerState.progressFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = ringColor,
                    trackColor = FrostWhite.copy(alpha = 0.16f)
                )

                // Timer Ring Card
                FrostedGlassCard(
                    cornerRadius = 26.dp,
                    emphasized = true
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = ringColor.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, ringColor.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = step?.category?.badgeLabel?.uppercase() ?: "",
                                style = MaterialTheme.typography.labelMedium,
                                color = ringColor,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = step?.title ?: "",
                            style = MaterialTheme.typography.headlineLarge,
                            color = FrostWhite,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = step?.subtitle ?: "",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SoftSlate,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        val totalDur = (step?.durationSeconds ?: 1).coerceAtLeast(1)
                        val sweepFraction = (playerState.stepRemainingSeconds.toFloat() / totalDur.toFloat()).coerceIn(0f, 1f)

                        Box(
                            modifier = Modifier.size(172.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val strokePx = 10.dp.toPx()
                                drawArc(
                                    color = FrostWhite.copy(alpha = 0.14f),
                                    startAngle = -90f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                                )
                                drawArc(
                                    color = ringColor,
                                    startAngle = -90f,
                                    sweepAngle = 360f * sweepFraction,
                                    useCenter = false,
                                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = formatMinSec(playerState.stepRemainingSeconds),
                                    style = MaterialTheme.typography.displayLarge.tabular(),
                                    color = FrostWhite
                                )
                                Text(
                                    text = step?.targetRepsText ?: "",
                                    style = MaterialTheme.typography.labelLarge.tabular(),
                                    color = ringColor
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = onPreviousStep,
                                enabled = playerState.currentStepIndex > 0,
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .background(GlassSurfaceStrong)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SkipPrevious,
                                    contentDescription = "Previous step",
                                    tint = if (playerState.currentStepIndex > 0) FrostWhite else SoftSlate.copy(alpha = 0.4f)
                                )
                            }

                            Button(
                                onClick = onTogglePlayPause,
                                modifier = Modifier
                                    .size(width = 112.dp, height = 56.dp)
                                    .testTag("player_play_pause_button"),
                                shape = RoundedCornerShape(28.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ringColor,
                                    contentColor = Color(0xFF0F172A)
                                )
                            ) {
                                Icon(
                                    imageVector = if (playerState.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = stringResource(R.string.cd_play_pause),
                                    modifier = Modifier.size(28.dp)
                                )
                            }

                            IconButton(
                                onClick = onNextStep,
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .background(GlassSurfaceStrong)
                                    .testTag("player_skip_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SkipNext,
                                    contentDescription = stringResource(R.string.cd_skip_step),
                                    tint = FrostWhite
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        TextButton(
                            onClick = { onAddSeconds(15) },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                        ) {
                            Text(
                                text = if (isRestStep) "+15s Rest" else "+15s",
                                style = MaterialTheme.typography.labelLarge.tabular(),
                                color = SoftSlate
                            )
                        }
                    }
                }

                // 1-Line Form Cue Card
                FrostedGlassCard(cornerRadius = 20.dp) {
                    Text(
                        text = "FORM CUE",
                        style = MaterialTheme.typography.labelSmall,
                        color = SkyCyan
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = step?.formCue ?: "",
                        style = MaterialTheme.typography.bodyLarge,
                        color = FrostWhite
                    )
                }

                // Tap-to-Count 200m Compound Lap Card
                FrostedGlassCard(
                    cornerRadius = 24.dp,
                    emphasized = isLapStep
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Loop,
                                contentDescription = null,
                                tint = AmberGlow,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "200m Lap Counter",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = FrostWhite
                                )
                                Text(
                                    text = "Goal ${playerState.plan.targetLaps} laps",
                                    style = MaterialTheme.typography.labelMedium.tabular(),
                                    color = SoftSlate
                                )
                            }
                        }
                        Text(
                            text = "${playerState.lapsCompleted} / ${playerState.plan.targetLaps}",
                            style = MaterialTheme.typography.headlineMedium.tabular(),
                            color = AmberGlow
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "${String.format(Locale.US, "%.2f", playerState.distanceMeters / 1000.0)} km",
                                style = MaterialTheme.typography.displayMedium.tabular(),
                                color = FrostWhite
                            )
                            Text(
                                text = "${playerState.distanceMeters} m",
                                style = MaterialTheme.typography.labelMedium.tabular(),
                                color = EmeraldVital
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = onDecrementLap,
                                enabled = playerState.lapsCompleted > 0,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("lap_decrement_button"),
                                contentPadding = PaddingValues(0.dp),
                                shape = CircleShape,
                                border = BorderStroke(1.dp, GlassBorder),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = FrostWhite)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Remove,
                                    contentDescription = stringResource(R.string.cd_remove_lap)
                                )
                            }

                            Button(
                                onClick = onIncrementLap,
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 52.dp)
                                    .testTag("lap_increment_button"),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AmberGlow,
                                    contentColor = Color(0xFF1A1000)
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = stringResource(R.string.cd_add_lap),
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "+1 Lap (200m)",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDiscardDialog) {
        AlertDialog(
            onDismissRequest = { showDiscardDialog = false },
            containerColor = ModalDarkCard,
            title = { Text("End Session?", color = FrostWhite) },
            text = { Text("Save summary or exit without saving.", color = SoftSlate) },
            confirmButton = {
                Button(
                    onClick = {
                        showDiscardDialog = false
                        onDiscardAndClose()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AmberGlow,
                        contentColor = Color(0xFF1A1000)
                    ),
                    modifier = Modifier.testTag("confirm_end_session_button")
                ) {
                    Text("End & Exit")
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(
                        onClick = {
                            showDiscardDialog = false
                            onFinishToSummary()
                        }
                    ) {
                        Text("Save Summary", color = EmeraldVital)
                    }
                    TextButton(
                        onClick = { showDiscardDialog = false }
                    ) {
                        Text("Resume", color = SoftSlate)
                    }
                }
            }
        )
    }
}

@Composable
private fun WorkoutSummaryContent(
    playerState: PlayerState,
    onSaveAndClose: () -> Unit,
    onDiscardAndClose: () -> Unit
) {
    val elapsedMinutes = (playerState.totalElapsedSeconds / 60.0).roundToInt()
        .coerceAtLeast(if (playerState.lapsCompleted > 0) 5 else playerState.plan.totalDurationMinutes / 2)
    val distanceKm = playerState.distanceMeters / 1000.0

    Column(
        modifier = Modifier
            .widthIn(max = 600.dp)
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = null,
            tint = EmeraldVital,
            modifier = Modifier.size(64.dp)
        )
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = "Session Complete",
            style = MaterialTheme.typography.displayMedium,
            color = FrostWhite,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "${playerState.plan.splitType.shortTitle} · Wk ${playerState.plan.weekNumber}",
            style = MaterialTheme.typography.bodyMedium,
            color = SoftSlate,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(22.dp))

        FrostedGlassCard(cornerRadius = 24.dp, emphasized = true) {
            SummaryMetricRow("Compound Laps", "${playerState.lapsCompleted} laps")
            Spacer(modifier = Modifier.height(10.dp))
            SummaryMetricRow("Distance", "${String.format(Locale.US, "%.2f", distanceKm)} km")
            Spacer(modifier = Modifier.height(10.dp))
            SummaryMetricRow("Duration", "$elapsedMinutes min")
            Spacer(modifier = Modifier.height(10.dp))
            SummaryMetricRow("Active Burn", "${playerState.estimatedCaloriesLive.coerceAtLeast(40)} kcal")
        }

        Spacer(modifier = Modifier.height(22.dp))

        Button(
            onClick = onSaveAndClose,
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 54.dp)
                .testTag("save_completed_session_button"),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = EmeraldVital,
                contentColor = Color(0xFF032016)
            )
        ) {
            Text(
                text = "Save Session",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        TextButton(
            onClick = onDiscardAndClose,
            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
        ) {
            Text("Discard", color = SoftSlate)
        }
    }
}

@Composable
private fun SummaryMetricRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyLarge, color = SoftSlate)
        Text(text = value, style = MaterialTheme.typography.titleLarge.tabular(), color = FrostWhite)
    }
}

private fun formatMinSec(totalSeconds: Int): String {
    val clamped = totalSeconds.coerceAtLeast(0)
    val mins = clamped / 60
    val secs = clamped % 60
    return String.format(Locale.US, "%02d:%02d", mins, secs)
}
