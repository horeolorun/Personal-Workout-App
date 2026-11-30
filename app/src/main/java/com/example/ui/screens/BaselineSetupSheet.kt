package com.example.ui.screens

import android.app.DatePickerDialog
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.UserProfileEntity
import com.example.domain.DateInfo
import com.example.domain.FitnessLevel
import com.example.domain.WorkoutEngine
import com.example.ui.components.FrostedGlassCard
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.DeepNightBottom
import com.example.ui.theme.EmeraldVital
import com.example.ui.theme.FrostWhite
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassSurfaceStrong
import com.example.ui.theme.SkyCyan
import com.example.ui.theme.SoftSlate
import com.example.ui.theme.tabular
import java.util.Locale

@Composable
fun BaselineSetupSheet(
    profile: UserProfileEntity,
    resetMode: Boolean,
    onDismiss: () -> Unit,
    onSave: (
        weightKg: Double,
        targetWeightKg: Double,
        heightCm: Int,
        age: Int,
        fitnessLevel: FitnessLevel,
        startDateEpochDay: Long,
        resetAllSampleData: Boolean
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onDismiss)

    val context = LocalContext.current
    val today = remember { DateInfo.now() }

    var weightText by remember(profile, resetMode) {
        mutableStateOf(String.format(Locale.US, "%.1f", profile.currentWeightKg))
    }
    var targetWeightText by remember(profile, resetMode) {
        mutableStateOf(String.format(Locale.US, "%.1f", profile.targetWeightKg))
    }
    var heightText by remember(profile, resetMode) {
        mutableStateOf(profile.heightCm.toString())
    }
    var ageText by remember(profile, resetMode) {
        mutableStateOf(profile.age.toString())
    }
    var selectedLevel by remember(profile, resetMode) {
        mutableStateOf(
            runCatching { FitnessLevel.valueOf(profile.fitnessLevelName) }
                .getOrDefault(FitnessLevel.BEGINNER)
        )
    }
    var startEpochDay by remember(profile, resetMode) {
        mutableLongStateOf(if (resetMode) today.epochDay else profile.startDateEpochDay)
    }

    val weight = weightText.toDoubleOrNull()
    val targetWeight = targetWeightText.toDoubleOrNull()
    val height = heightText.toIntOrNull()
    val age = ageText.toIntOrNull()

    val isValid = weight != null && weight in 30.0..300.0 &&
        targetWeight != null && targetWeight in 30.0..300.0 &&
        height != null && height in 120..230 &&
        age != null && age in 13..100

    val previewWeight = weight ?: profile.currentWeightKg
    val previewTarget = targetWeight ?: profile.targetWeightKg
    val previewHeight = height ?: profile.heightCm
    val bmi = WorkoutEngine.calculateBmi(previewWeight, previewHeight.toDouble())
    val weeklyRate = WorkoutEngine.calculateWeeklyLossRate(previewWeight, previewTarget)
    val milestones = WorkoutEngine.calculateMilestones(previewWeight, previewTarget)
    val startDateInfo = DateInfo.fromEpochDay(startEpochDay)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DeepNightBottom.copy(alpha = 0.96f))
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (resetMode) "Start Your 1-Year Plan" else "Baseline & Targets",
                        style = MaterialTheme.typography.headlineLarge,
                        color = FrostWhite
                    )
                    Text(
                        text = if (resetMode) {
                            "Replaces sample preview with today's personal metrics."
                        } else {
                            "Editable anytime · Updates 52-week projections"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = SoftSlate
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(GlassSurfaceStrong)
                        .testTag("baseline_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close baseline setup",
                        tint = FrostWhite
                    )
                }
            }

            // Inputs Card
            FrostedGlassCard(cornerRadius = 24.dp, emphasized = true) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MetricTextField(
                        value = weightText,
                        onValueChange = { weightText = it },
                        label = "Current Weight (kg)",
                        isError = weight == null || weight !in 30.0..300.0,
                        keyboardType = KeyboardType.Decimal,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("baseline_weight_input")
                    )
                    MetricTextField(
                        value = targetWeightText,
                        onValueChange = { targetWeightText = it },
                        label = "1-Year Target (kg)",
                        isError = targetWeight == null || targetWeight !in 30.0..300.0,
                        keyboardType = KeyboardType.Decimal,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("baseline_target_input")
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MetricTextField(
                        value = heightText,
                        onValueChange = { heightText = it },
                        label = "Height (cm)",
                        isError = height == null || height !in 120..230,
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("baseline_height_input")
                    )
                    MetricTextField(
                        value = ageText,
                        onValueChange = { ageText = it },
                        label = "Age",
                        isError = age == null || age !in 13..100,
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("baseline_age_input")
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Fitness Level",
                    style = MaterialTheme.typography.labelLarge,
                    color = SoftSlate
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FitnessLevel.entries.forEach { level ->
                        val selected = selectedLevel == level
                        FilterChip(
                            selected = selected,
                            onClick = { selectedLevel = level },
                            label = { Text(level.label) },
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("fitness_level_${level.name.lowercase()}"),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AmberGlow,
                                selectedLabelColor = Color(0xFF1A1000),
                                containerColor = GlassSurfaceStrong,
                                labelColor = FrostWhite
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = GlassBorder,
                                selectedBorderColor = AmberGlow
                            )
                        )
                    }
                }
                Text(
                    text = selectedLevel.subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = SoftSlate
                )

                Spacer(modifier = Modifier.height(14.dp))
                OutlinedButton(
                    onClick = {
                        DatePickerDialog(
                            context,
                            { _, y, m, d ->
                                startEpochDay = DateInfo.fromYmd(y, m + 1, d).epochDay
                            },
                            startDateInfo.year,
                            startDateInfo.month - 1,
                            startDateInfo.dayOfMonth
                        ).show()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, GlassBorder),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = FrostWhite)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarToday,
                        contentDescription = null,
                        tint = SkyCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Start Date: ${startDateInfo.formattedFull()}")
                }
            }

            // Auto-Calculated BMI & 52-Week Projection Card
            FrostedGlassCard(cornerRadius = 24.dp) {
                Text(
                    text = "52-Week Projection & BMI",
                    style = MaterialTheme.typography.titleMedium,
                    color = FrostWhite
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Calculated BMI", style = MaterialTheme.typography.labelSmall, color = SoftSlate)
                        Text(
                            text = "${String.format(Locale.US, "%.1f", bmi.value)} · ${bmi.category}",
                            style = MaterialTheme.typography.titleLarge.tabular(),
                            color = FrostWhite
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Weekly Target Rate", style = MaterialTheme.typography.labelSmall, color = SoftSlate)
                        Text(
                            text = "-${String.format(Locale.US, "%.2f", weeklyRate)} kg/wk",
                            style = MaterialTheme.typography.titleLarge.tabular(),
                            color = if (weeklyRate <= 1.0) EmeraldVital else AmberGlow
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    milestones.forEach { milestone ->
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White.copy(alpha = 0.08f),
                            border = BorderStroke(1.dp, GlassBorder)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "W${milestone.weekNumber}",
                                    style = MaterialTheme.typography.labelSmall.tabular(),
                                    color = SkyCyan
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${String.format(Locale.US, "%.1f", milestone.projectedWeightKg)}",
                                    style = MaterialTheme.typography.titleMedium.tabular(),
                                    color = FrostWhite
                                )
                                Text(
                                    text = "kg",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SoftSlate
                                )
                            }
                        }
                    }
                }
            }

            Button(
                onClick = {
                    if (isValid && weight != null && targetWeight != null && height != null && age != null) {
                        onSave(
                            weight,
                            targetWeight,
                            height,
                            age,
                            selectedLevel,
                            startEpochDay,
                            resetMode
                        )
                    }
                },
                enabled = isValid,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 54.dp)
                    .testTag("baseline_save_button"),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AmberGlow,
                    contentColor = Color(0xFF1A1000)
                )
            ) {
                Text(
                    text = if (resetMode) "Reset Sample Data & Start My Plan" else "Save Baseline Metrics",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}

@Composable
private fun MetricTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    isError: Boolean,
    keyboardType: KeyboardType,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        isError = isError,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        modifier = modifier,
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
