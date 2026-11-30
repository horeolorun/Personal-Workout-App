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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.DaySlot
import com.example.domain.EveningWorkoutPlan
import com.example.domain.WorkoutEngine
import com.example.domain.WorkoutSplitType
import com.example.domain.WorkoutStepCategory
import com.example.ui.StrideUiState
import com.example.ui.components.FrostedGlassCard
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.EmeraldVital
import com.example.ui.theme.FrostWhite
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassSubtle
import com.example.ui.theme.SkyCyan
import com.example.ui.theme.SoftSlate
import com.example.ui.theme.tabular
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun PlanScreen(
    uiState: StrideUiState,
    initialSelectedDay: DaySlot?,
    contentPadding: PaddingValues,
    onStartWorkout: (EveningWorkoutPlan) -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = uiState.profile ?: return
    var previewWeek by remember(uiState.programWeek) { mutableIntStateOf(uiState.programWeek) }
    var expandedSplit by remember(initialSelectedDay) {
        mutableStateOf<WorkoutSplitType?>(
            initialSelectedDay?.let { WorkoutSplitType.forDaySlot(it) }
                ?: WorkoutSplitType.forDaySlot(uiState.today.daySlot)
                ?: WorkoutSplitType.MONDAY_ENDURANCE_CORE
        )
    }

    val previewPlans = remember(previewWeek, uiState.fitnessLevel, profile.currentWeightKg) {
        WorkoutSplitType.entries.map { split ->
            WorkoutEngine.generateWorkout(split, previewWeek, uiState.fitnessLevel, profile.currentWeightKg)
        }
    }
    val previewBlock = WorkoutEngine.blockForWeek(previewWeek)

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
                Column {
                    Text(
                        text = "Evening Workouts",
                        style = MaterialTheme.typography.displayMedium,
                        color = FrostWhite
                    )
                    Text(
                        text = "Zero gear · 200m loop · 4-week scaling",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SoftSlate
                    )
                }
            }

            // 52-Week Progression Slider
            item {
                FrostedGlassCard(cornerRadius = 22.dp, emphasized = true) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.TrendingUp,
                                contentDescription = null,
                                tint = AmberGlow,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "52-Week Scaling",
                                style = MaterialTheme.typography.titleMedium,
                                color = FrostWhite
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = AmberGlow.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, AmberGlow.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = "Wk $previewWeek · B$previewBlock/13",
                                style = MaterialTheme.typography.labelMedium.tabular(),
                                color = AmberGlow,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Slider(
                        value = previewWeek.toFloat(),
                        onValueChange = { previewWeek = it.roundToInt().coerceIn(1, 52) },
                        valueRange = 1f..52f,
                        steps = 50,
                        modifier = Modifier.testTag("week_progression_slider"),
                        colors = SliderDefaults.colors(
                            thumbColor = AmberGlow,
                            activeTrackColor = AmberGlow,
                            inactiveTrackColor = FrostWhite.copy(alpha = 0.2f)
                        )
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (previewWeek == uiState.programWeek) "Current Week" else "Preview Week $previewWeek",
                            style = MaterialTheme.typography.labelMedium,
                            color = SoftSlate
                        )
                        Text(
                            text = "Block $previewBlock of 13",
                            style = MaterialTheme.typography.labelMedium.tabular(),
                            color = SkyCyan
                        )
                    }
                }
            }

            // 4 Training Evenings (Progressive Disclosure)
            items(previewPlans, key = { it.splitType.name }) { plan ->
                val isExpanded = expandedSplit == plan.splitType
                val isTodaySplit = uiState.today.daySlot == plan.splitType.daySlot

                FrostedGlassCard(
                    cornerRadius = 22.dp,
                    emphasized = isTodaySplit,
                    onClick = {
                        expandedSplit = if (isExpanded) null else plan.splitType
                    },
                    modifier = Modifier.testTag("split_card_${plan.splitType.daySlot.name.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = plan.splitType.shortTitle,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = FrostWhite
                                )
                                if (isTodaySplit) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = AmberGlow.copy(alpha = 0.22f)
                                    ) {
                                        Text(
                                            text = "TODAY",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = AmberGlow,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${plan.totalDurationMinutes} min · ${plan.targetLaps} laps (${String.format(Locale.US, "%.1f", plan.targetDistanceMeters / 1000.0)} km) · ${plan.estimatedCalories} kcal",
                                style = MaterialTheme.typography.bodyMedium.tabular(),
                                color = SoftSlate
                            )
                        }
                        IconButton(
                            onClick = {
                                expandedSplit = if (isExpanded) null else plan.splitType
                            },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = "Toggle workout steps",
                                tint = FrostWhite
                            )
                        }
                    }

                    AnimatedVisibility(visible = isExpanded) {
                        Column {
                            Spacer(modifier = Modifier.height(10.dp))
                            HorizontalDivider(color = GlassBorder)
                            Spacer(modifier = Modifier.height(10.dp))

                            plan.steps.filter { it.category != WorkoutStepCategory.REST }.forEachIndexed { idx, step ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 5.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${idx + 1}. ${step.title}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = FrostWhite
                                        )
                                        Text(
                                            text = step.subtitle,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = SoftSlate.copy(alpha = 0.85f)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = GlassSubtle
                                    ) {
                                        Text(
                                            text = step.targetRepsText,
                                            style = MaterialTheme.typography.labelMedium.tabular(),
                                            color = if (step.category == WorkoutStepCategory.COMPOUND_LAPS) AmberGlow else EmeraldVital,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = { onStartWorkout(plan) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("start_split_${plan.splitType.daySlot.name.lowercase()}"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AmberGlow,
                                    contentColor = Color(0xFF1A1000)
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.cta_start),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }
                }
            }

            // Wed–Fri Rest Days Strip
            item {
                FrostedGlassCard(cornerRadius = 20.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.NightsStay,
                                contentDescription = null,
                                tint = SkyCyan,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Wed · Thu · Fri",
                                style = MaterialTheme.typography.titleMedium,
                                color = FrostWhite
                            )
                        }
                        Text(
                            text = "Rest & Recovery",
                            style = MaterialTheme.typography.labelLarge,
                            color = SkyCyan
                        )
                    }
                }
            }
        }
    }
}
