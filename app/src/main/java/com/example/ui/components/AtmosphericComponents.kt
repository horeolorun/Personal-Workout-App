package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.WeightLogEntity
import com.example.domain.DaySlot
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.DeepNightBottom
import com.example.ui.theme.DeepTwilightMid
import androidx.compose.foundation.layout.defaultMinSize
import com.example.ui.theme.DeepTwilightTop
import com.example.ui.theme.DuskAmberTop
import com.example.ui.theme.DuskNavyBottom
import com.example.ui.theme.DuskVioletMid
import com.example.ui.theme.EmeraldVital
import com.example.ui.theme.FrostWhite
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassSubtle
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.GlassSurfaceStrong
import com.example.ui.theme.GoldenPlumMid
import com.example.ui.theme.GoldenSlateBottom
import com.example.ui.theme.GoldenSunsetTop
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.RestIndigoMid
import com.example.ui.theme.RestMistTop
import com.example.ui.theme.RestNightBottom
import com.example.ui.theme.SkyCyan
import com.example.ui.theme.SoftSlate
import com.example.ui.theme.tabular
import java.util.Locale
import kotlin.math.max
import kotlin.math.min

@Composable
fun AtmosphericBackground(
    hourOfDay: Int,
    isRestDay: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val targetStops = when {
        isRestDay -> Triple(RestMistTop, RestIndigoMid, RestNightBottom)
        hourOfDay < 18 -> Triple(DuskAmberTop, DuskVioletMid, DuskNavyBottom)
        hourOfDay < 20 -> Triple(GoldenSunsetTop, GoldenPlumMid, GoldenSlateBottom)
        else -> Triple(DeepTwilightTop, DeepTwilightMid, DeepNightBottom)
    }

    val topColor by animateColorAsState(
        targetValue = targetStops.first,
        animationSpec = tween(durationMillis = 900),
        label = "bg_top"
    )
    val midColor by animateColorAsState(
        targetValue = targetStops.second,
        animationSpec = tween(durationMillis = 900),
        label = "bg_mid"
    )
    val bottomColor by animateColorAsState(
        targetValue = targetStops.third,
        animationSpec = tween(durationMillis = 900),
        label = "bg_bottom"
    )

    val glowColor = if (isRestDay) SkyCyan.copy(alpha = 0.16f) else AmberGlow.copy(alpha = 0.18f)

    Box(
        modifier = modifier
            .fillMaxSize()
            .drawBehind {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(topColor, midColor, bottomColor)
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(glowColor, Color.Transparent),
                        center = Offset(size.width * 0.82f, size.height * 0.14f),
                        radius = size.width * 0.72f
                    ),
                    radius = size.width * 0.72f,
                    center = Offset(size.width * 0.82f, size.height * 0.14f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White.copy(alpha = 0.05f), Color.Transparent),
                        center = Offset(size.width * 0.12f, size.height * 0.55f),
                        radius = size.width * 0.65f
                    ),
                    radius = size.width * 0.65f,
                    center = Offset(size.width * 0.12f, size.height * 0.55f)
                )
            }
    ) {
        content()
    }
}

@Composable
fun FrostedGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    emphasized: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val bgColor = if (emphasized) GlassSurfaceStrong else GlassSurface
    val cardModifier = if (onClick != null) {
        modifier
            .clip(shape)
            .clickable(onClick = onClick)
    } else {
        modifier
    }
    Surface(
        modifier = cardModifier,
        shape = shape,
        color = bgColor,
        border = BorderStroke(1.dp, GlassBorder),
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            content = content
        )
    }
}

@Composable
fun WeeklyScheduleStrip(
    todaySlot: DaySlot,
    completedDaysThisWeek: Set<DaySlot>,
    onTrainingDayTap: (DaySlot) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        DaySlot.entries.forEach { day ->
            val isToday = day == todaySlot
            val isDone = day in completedDaysThisWeek
            val isTraining = day.isTrainingDay

            val pillBg = when {
                isToday && isTraining -> AmberGlow
                isToday && !isTraining -> SkyCyan.copy(alpha = 0.28f)
                isDone -> EmeraldVital.copy(alpha = 0.24f)
                isTraining -> GlassSurface
                else -> GlassSubtle
            }
            val borderColor = when {
                isToday -> FrostWhite.copy(alpha = 0.75f)
                isDone -> EmeraldVital.copy(alpha = 0.6f)
                isTraining -> GlassBorder
                else -> Color.Transparent
            }
            val textColor = when {
                isToday && isTraining -> Color(0xFF1A1000)
                isTraining || isToday -> FrostWhite
                else -> MutedSlate
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .then(
                        if (isTraining) {
                            Modifier.clickable { onTrainingDayTap(day) }
                        } else {
                            Modifier
                        }
                    )
                    .defaultMinSize(minWidth = 44.dp, minHeight = 48.dp)
                    .padding(horizontal = 2.dp, vertical = 4.dp)
            ) {
                Text(
                    text = day.shortLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isToday) FrostWhite else SoftSlate
                )
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(pillBg)
                        .border(1.dp, borderColor, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        isDone -> Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "${day.fullName} completed",
                            tint = if (isToday && isTraining) Color(0xFF1A1000) else EmeraldVital,
                            modifier = Modifier.size(16.dp)
                        )
                        !isTraining -> Icon(
                            imageVector = Icons.Rounded.NightsStay,
                            contentDescription = "${day.fullName} rest day",
                            tint = textColor,
                            modifier = Modifier.size(14.dp)
                        )
                        else -> Text(
                            text = "200",
                            style = MaterialTheme.typography.labelSmall.tabular().copy(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = textColor
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun WeightTrendChart(
    startWeightKg: Double,
    targetWeightKg: Double,
    startEpochDay: Long,
    weightLogs: List<WeightLogEntity>,
    modifier: Modifier = Modifier
) {
    val textMeasurer: TextMeasurer = rememberTextMeasurer()
    val axisLabelStyle = TextStyle(
        color = SoftSlate.copy(alpha = 0.78f),
        fontSize = 11.sp,
        fontFeatureSettings = "tnum"
    )

    val allWeights = buildList {
        add(startWeightKg)
        add(targetWeightKg)
        addAll(weightLogs.map { it.weightKg })
    }
    val rawMin = allWeights.minOrNull() ?: 60.0
    val rawMax = allWeights.maxOrNull() ?: 90.0
    val paddingKg = max(2.0, (rawMax - rawMin) * 0.18)
    val minKg = (rawMin - paddingKg)
    val maxKg = (rawMax + paddingKg)
    val spanKg = max(1.0, maxKg - minKg)

    val plottedPoints = weightLogs.sortedBy { it.dateEpochDay }.map { log ->
        val weekFloat = ((log.dateEpochDay - startEpochDay).toFloat() / 7f).coerceIn(0f, 52f)
        weekFloat to log.weightKg
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
        ) {
            val leftPad = 44.dp.toPx()
            val rightPad = 14.dp.toPx()
            val topPad = 12.dp.toPx()
            val bottomPad = 28.dp.toPx()
            val chartW = (size.width - leftPad - rightPad).coerceAtLeast(1f)
            val chartH = (size.height - topPad - bottomPad).coerceAtLeast(1f)

            fun xForWeek(week: Float): Float = leftPad + (week / 52f) * chartW
            fun yForKg(kg: Double): Float {
                val ratio = ((kg - minKg) / spanKg).toFloat().coerceIn(0f, 1f)
                return topPad + chartH * (1f - ratio)
            }

            // Horizontal dashed guide lines & kg labels (3 levels: max, mid, min)
            val gridValues = listOf(maxKg, (maxKg + minKg) / 2.0, minKg)
            gridValues.forEach { kgVal ->
                val y = yForKg(kgVal)
                drawLine(
                    color = FrostWhite.copy(alpha = 0.12f),
                    start = Offset(leftPad, y),
                    end = Offset(size.width - rightPad, y),
                    strokeWidth = 1.dp.toPx()
                )
                val label = String.format(Locale.US, "%.0f", kgVal)
                val measured = textMeasurer.measure(label, axisLabelStyle)
                drawText(
                    textLayoutResult = measured,
                    topLeft = Offset(0f, y - measured.size.height / 2f)
                )
            }

            // X-axis milestone labels
            val weekTicks = listOf(0f to "W1", 13f to "W13", 26f to "W26", 39f to "W39", 52f to "W52")
            weekTicks.forEach { (w, lbl) ->
                val x = xForWeek(w)
                val measured = textMeasurer.measure(lbl, axisLabelStyle)
                drawText(
                    textLayoutResult = measured,
                    topLeft = Offset(
                        (x - measured.size.width / 2f).coerceIn(leftPad, size.width - measured.size.width),
                        topPad + chartH + 8.dp.toPx()
                    )
                )
            }

            // 1-Year Target Trendline (dashed SkyCyan)
            val targetStart = Offset(xForWeek(0f), yForKg(startWeightKg))
            val targetEnd = Offset(xForWeek(52f), yForKg(targetWeightKg))
            drawLine(
                color = SkyCyan.copy(alpha = 0.72f),
                start = targetStart,
                end = targetEnd,
                strokeWidth = 2.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f),
                cap = StrokeCap.Round
            )

            // Actual logged weight line & area
            if (plottedPoints.isNotEmpty()) {
                val offsets = plottedPoints.map { (w, kg) -> Offset(xForWeek(w), yForKg(kg)) }

                if (offsets.size >= 2) {
                    val linePath = Path().apply {
                        moveTo(offsets.first().x, offsets.first().y)
                        for (i in 1 until offsets.size) {
                            lineTo(offsets[i].x, offsets[i].y)
                        }
                    }
                    val fillPath = Path().apply {
                        addPath(linePath)
                        lineTo(offsets.last().x, topPad + chartH)
                        lineTo(offsets.first().x, topPad + chartH)
                        close()
                    }
                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(AmberGlow.copy(alpha = 0.32f), Color.Transparent),
                            startY = topPad,
                            endY = topPad + chartH
                        )
                    )
                    drawPath(
                        path = linePath,
                        color = AmberGlow,
                        style = Stroke(
                            width = 3.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                }

                offsets.forEach { pt ->
                    drawCircle(
                        color = Color(0xFF0F172A),
                        radius = 6.dp.toPx(),
                        center = pt
                    )
                    drawCircle(
                        color = AmberGlow,
                        radius = 4.dp.toPx(),
                        center = pt
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            LegendItem(color = AmberGlow, label = "Actual Weight")
            LegendItem(color = SkyCyan, label = "1-Year Target Trendline")
        }
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = SoftSlate
        )
    }
}
