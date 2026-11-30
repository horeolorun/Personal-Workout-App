package com.example.domain

import kotlin.math.max
import kotlin.math.roundToInt

enum class FitnessLevel(val label: String, val subtitle: String) {
    BEGINNER("Beginner", "Steady pacing, joint-friendly bodyweight progressions"),
    INTERMEDIATE("Intermediate", "Higher 200m lap cadence & denser HIIT circuits")
}

enum class WorkoutStepCategory(val badgeLabel: String) {
    COMPOUND_LAPS("200m Compound"),
    BODYWEIGHT("Bodyweight"),
    REST("Interval Rest"),
    MOBILITY("Mobility Flow")
}

enum class WorkoutSplitType(
    val daySlot: DaySlot,
    val shortTitle: String,
    val fullTitle: String,
    val focusTag: String
) {
    MONDAY_ENDURANCE_CORE(
        daySlot = DaySlot.MONDAY,
        shortTitle = "Mon: Endurance & Core",
        fullTitle = "Mon: Endurance & Core",
        focusTag = "200m Laps + Core"
    ),
    TUESDAY_HIIT_LOWER(
        daySlot = DaySlot.TUESDAY,
        shortTitle = "Tue: 200m HIIT & Legs",
        fullTitle = "Tue: 200m HIIT & Legs",
        focusTag = "200m Intervals + Legs"
    ),
    SATURDAY_FULL_CONDITIONING(
        daySlot = DaySlot.SATURDAY,
        shortTitle = "Sat: Full-Body Burn",
        fullTitle = "Sat: Full-Body Burn",
        focusTag = "200m Laps + Full Body"
    ),
    SUNDAY_STEADY_MOBILITY(
        daySlot = DaySlot.SUNDAY,
        shortTitle = "Sun: Long Laps & Mobility",
        fullTitle = "Sun: Long Laps & Mobility",
        focusTag = "Long Laps + Mobility"
    );

    companion object {
        fun forDaySlot(daySlot: DaySlot): WorkoutSplitType? {
            return entries.firstOrNull { it.daySlot == daySlot }
        }
    }
}

data class WorkoutStep(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: WorkoutStepCategory,
    val durationSeconds: Int,
    val targetRepsText: String,
    val targetLaps: Int = 0,
    val formCue: String
)

data class EveningWorkoutPlan(
    val splitType: WorkoutSplitType,
    val weekNumber: Int,
    val blockNumber: Int,
    val totalDurationMinutes: Int,
    val targetLaps: Int,
    val targetDistanceMeters: Int,
    val estimatedCalories: Int,
    val intensityNote: String,
    val steps: List<WorkoutStep>
)

data class BmiResult(
    val value: Double,
    val category: String
)

data class WeekMilestone(
    val weekNumber: Int,
    val label: String,
    val projectedWeightKg: Double
)

data class CountdownResult(
    val nextSessionDay: DaySlot,
    val nextSessionTitle: String,
    val days: Int,
    val hours: Int,
    val minutes: Int
)

data class RestDayGuidance(
    val hydrationLiters: Double,
    val stepTarget: Int,
    val recoveryTip: String,
    val eveningHabitCue: String
)

object WorkoutEngine {
    const val COMPOUND_LAP_METERS = 200
    const val TARGET_SESSIONS_PER_WEEK = 4
    const val TOTAL_WEEKS = 52
    const val BLOCK_WEEKS = 4
    const val DEFAULT_EVENING_HOUR = 18
    const val DEFAULT_EVENING_MINUTE = 30

    fun calculateBmi(weightKg: Double, heightCm: Double): BmiResult {
        val heightM = (heightCm / 100.0).coerceAtLeast(1.0)
        val bmi = weightKg / (heightM * heightM)
        val category = when {
            bmi < 18.5 -> "Underweight"
            bmi < 25.0 -> "Healthy"
            bmi < 30.0 -> "Overweight"
            else -> "Elevated BMI"
        }
        return BmiResult(value = bmi, category = category)
    }

    fun calculateWeeklyLossRate(startWeightKg: Double, targetWeightKg: Double): Double {
        return ((startWeightKg - targetWeightKg) / TOTAL_WEEKS.toDouble()).coerceAtLeast(0.0)
    }

    fun calculateMilestones(startWeightKg: Double, targetWeightKg: Double): List<WeekMilestone> {
        val delta = startWeightKg - targetWeightKg
        val points = listOf(13 to "Q1 · Wk 13", 26 to "Halfway · Wk 26", 39 to "Q3 · Wk 39", 52 to "Goal · Wk 52")
        return points.map { (week, label) ->
            val projected = startWeightKg - (delta * (week / TOTAL_WEEKS.toDouble()))
            WeekMilestone(
                weekNumber = week,
                label = label,
                projectedWeightKg = (projected * 10.0).roundToInt() / 10.0
            )
        }
    }

    fun currentProgramWeek(startEpochDay: Long, todayEpochDay: Long): Int {
        val elapsedDays = max(0L, todayEpochDay - startEpochDay)
        val week = (elapsedDays / 7L).toInt() + 1
        return week.coerceIn(1, TOTAL_WEEKS)
    }

    fun blockForWeek(weekNumber: Int): Int {
        return (((weekNumber.coerceIn(1, TOTAL_WEEKS) - 1) / BLOCK_WEEKS) + 1).coerceIn(1, 13)
    }

    fun countdownToNextSession(now: DateInfo): CountdownResult {
        val nowMinutesOfDay = now.hourOfDay * 60 + now.minute
        val sessionMinutesOfDay = DEFAULT_EVENING_HOUR * 60 + DEFAULT_EVENING_MINUTE

        // Search forward 0..7 days for next Mon/Tue/Sat/Sun evening
        for (offset in 0..7) {
            val candidate = DateInfo.fromEpochDay(now.epochDay + offset)
            if (candidate.daySlot.isTrainingDay) {
                val totalMinutesUntil = (offset * 24 * 60) + (sessionMinutesOfDay - nowMinutesOfDay)
                if (totalMinutesUntil > 0) {
                    val days = totalMinutesUntil / (24 * 60)
                    val rem = totalMinutesUntil % (24 * 60)
                    val hours = rem / 60
                    val minutes = rem % 60
                    val split = WorkoutSplitType.forDaySlot(candidate.daySlot)!!
                    return CountdownResult(
                        nextSessionDay = candidate.daySlot,
                        nextSessionTitle = split.shortTitle,
                        days = days,
                        hours = hours,
                        minutes = minutes
                    )
                }
            }
        }
        return CountdownResult(
            nextSessionDay = DaySlot.SATURDAY,
            nextSessionTitle = WorkoutSplitType.SATURDAY_FULL_CONDITIONING.shortTitle,
            days = 1,
            hours = 0,
            minutes = 0
        )
    }

    fun restDayGuidance(weightKg: Double, daySlot: DaySlot, fitnessLevel: FitnessLevel): RestDayGuidance {
        val hydration = ((weightKg * 0.035).coerceIn(2.2, 4.2) * 10).roundToInt() / 10.0
        val steps = if (fitnessLevel == FitnessLevel.BEGINNER) 7500 else 9500
        val (tip, habit) = when (daySlot) {
            DaySlot.WEDNESDAY -> "Gentle 20-minute post-dinner walk + calf/hip flexor decompression after Tue HIIT." to
                "Aim for 30g lean protein and early lights-out for muscle repair."
            DaySlot.THURSDAY -> "Mid-week reset: light shoulder & thoracic rotations plus steady hydration." to
                "Keep evening steps brisk without elevated heart-rate fatigue."
            DaySlot.FRIDAY -> "Pre-weekend primer: ankle circles, deep squat holds, and extra electrolytes." to
                "Prep running shoes for Saturday evening's full-body compound conditioning."
            else -> "Easy recovery walk and hydration focus." to "Stay consistent with evening movement."
        }
        return RestDayGuidance(
            hydrationLiters = hydration,
            stepTarget = steps,
            recoveryTip = tip,
            eveningHabitCue = habit
        )
    }

    fun generateWorkout(
        splitType: WorkoutSplitType,
        weekNumber: Int,
        fitnessLevel: FitnessLevel,
        userWeightKg: Double
    ): EveningWorkoutPlan {
        val block = blockForWeek(weekNumber) // 1..13, scales every 4 weeks
        val blockOffset = block - 1 // 0..12
        val levelBonus = if (fitnessLevel == FitnessLevel.INTERMEDIATE) 1 else 0

        // Progressive scaling every 4 weeks
        val coreRepsBoost = blockOffset * 2 + (levelBonus * 4)
        val legRepsBoost = blockOffset * 2 + (levelBonus * 4)
        val workSecBoost = (blockOffset / 2) * 5 + (levelBonus * 10)
        val restSec = (25 - blockOffset).coerceAtLeast(15)

        val steps = mutableListOf<WorkoutStep>()
        val targetLaps: Int

        when (splitType) {
            WorkoutSplitType.MONDAY_ENDURANCE_CORE -> {
                val openerLaps = 3 + (blockOffset / 2) + levelBonus
                val finisherLaps = 2 + ((blockOffset + 1) / 3) + levelBonus
                targetLaps = openerLaps + finisherLaps

                steps += WorkoutStep(
                    id = "mon_warmup",
                    title = "Brisk Compound Warm-Up",
                    subtitle = "200m Loop · Easy Rhythmic Pace",
                    category = WorkoutStepCategory.COMPOUND_LAPS,
                    durationSeconds = (openerLaps * 95).coerceAtLeast(240),
                    targetRepsText = "$openerLaps Laps (${openerLaps * 200}m)",
                    targetLaps = openerLaps,
                    formCue = "Tall posture, relaxed shoulders, nasal breathing. Tap +1 Lap each time you pass the start line."
                )
                steps += WorkoutStep(
                    id = "mon_plank",
                    title = "Forearm Plank Hold",
                    subtitle = "Core Stability · Zero Equipment",
                    category = WorkoutStepCategory.BODYWEIGHT,
                    durationSeconds = 35 + workSecBoost,
                    targetRepsText = "${35 + workSecBoost}s Hold",
                    formCue = "Stack elbows under shoulders, tuck pelvis slightly, squeeze glutes so lower back stays flat."
                )
                steps += restStep("mon_r1", restSec)
                steps += WorkoutStep(
                    id = "mon_deadbug",
                    title = "Alternating Dead Bugs",
                    subtitle = "Deep Core Control",
                    category = WorkoutStepCategory.BODYWEIGHT,
                    durationSeconds = 40 + (blockOffset * 2),
                    targetRepsText = "${12 + coreRepsBoost} Reps",
                    formCue = "Press lower back firmly into the mat/grass as opposite arm and leg extend slowly."
                )
                steps += restStep("mon_r2", restSec)
                steps += WorkoutStep(
                    id = "mon_bicycle",
                    title = "Slow-Tempo Bicycle Crunches",
                    subtitle = "Obliques & Midline",
                    category = WorkoutStepCategory.BODYWEIGHT,
                    durationSeconds = 40 + (blockOffset * 2),
                    targetRepsText = "${16 + coreRepsBoost} Reps",
                    formCue = "Rotate ribcage toward knee without pulling your neck; pause 1 second on each side."
                )
                steps += restStep("mon_r3", restSec)
                steps += WorkoutStep(
                    id = "mon_glute_bridge",
                    title = "Bodyweight Glute Bridges",
                    subtitle = "Posterior Chain & Core",
                    category = WorkoutStepCategory.BODYWEIGHT,
                    durationSeconds = 40 + (blockOffset * 2),
                    targetRepsText = "${15 + coreRepsBoost} Reps",
                    formCue = "Drive through heels, keep ribs tucked down at the top, and avoid arching your lower back."
                )
                steps += WorkoutStep(
                    id = "mon_finisher",
                    title = "Negative-Split Compound Laps",
                    subtitle = "200m Loop · Build Pace Each Lap",
                    category = WorkoutStepCategory.COMPOUND_LAPS,
                    durationSeconds = (finisherLaps * 85).coerceAtLeast(180),
                    targetRepsText = "$finisherLaps Laps (${finisherLaps * 200}m)",
                    targetLaps = finisherLaps,
                    formCue = "Start controlled on lap 1 and gradually quicken cadence on your final 200m stretch."
                )
            }

            WorkoutSplitType.TUESDAY_HIIT_LOWER -> {
                val warmupLaps = 2 + (levelBonus)
                val sprintPairs = 3 + (blockOffset / 2) + levelBonus
                targetLaps = warmupLaps + sprintPairs

                steps += WorkoutStep(
                    id = "tue_warmup",
                    title = "Warm-Up Compound Laps",
                    subtitle = "200m Loop · Loose Stride",
                    category = WorkoutStepCategory.COMPOUND_LAPS,
                    durationSeconds = warmupLaps * 95,
                    targetRepsText = "$warmupLaps Laps (${warmupLaps * 200}m)",
                    targetLaps = warmupLaps,
                    formCue = "Warm ankles and hips; swing arms gently before sprint intervals begin."
                )
                steps += WorkoutStep(
                    id = "tue_sprints",
                    title = "200m Stride / Walk Intervals",
                    subtitle = "$sprintPairs × (100m Fast + 100m Walk)",
                    category = WorkoutStepCategory.COMPOUND_LAPS,
                    durationSeconds = sprintPairs * 90,
                    targetRepsText = "$sprintPairs Laps (${sprintPairs * 200}m)",
                    targetLaps = sprintPairs,
                    formCue = "Run strong along the straightaway, recover with brisk walking around the bend. Tap each 200m lap."
                )
                steps += restStep("tue_r1", 30)
                steps += WorkoutStep(
                    id = "tue_squats",
                    title = "Tempo Bodyweight Squats",
                    subtitle = "Quads & Glutes",
                    category = WorkoutStepCategory.BODYWEIGHT,
                    durationSeconds = 45 + (blockOffset * 2),
                    targetRepsText = "${15 + legRepsBoost} Reps",
                    formCue = "Sit hips back and down over 2 seconds, knees track over toes, drive evenly through whole foot."
                )
                steps += restStep("tue_r2", restSec)
                steps += WorkoutStep(
                    id = "tue_lunges",
                    title = "Alternating Reverse Lunges",
                    subtitle = "Single-Leg Strength",
                    category = WorkoutStepCategory.BODYWEIGHT,
                    durationSeconds = 45 + (blockOffset * 2),
                    targetRepsText = "${12 + legRepsBoost} Reps",
                    formCue = "Step straight back like on train tracks, drop back knee softly, keep torso upright."
                )
                steps += restStep("tue_r3", restSec)
                steps += WorkoutStep(
                    id = "tue_calves",
                    title = "Single/Double Standing Calf Raises",
                    subtitle = "Ankle Spring & Stability",
                    category = WorkoutStepCategory.BODYWEIGHT,
                    durationSeconds = 40,
                    targetRepsText = "${20 + legRepsBoost} Reps",
                    formCue = "Pause for 1 full second at peak height and lower slowly with control."
                )
                steps += WorkoutStep(
                    id = "tue_pulses",
                    title = "Sumo Squat Hold & Pulses",
                    subtitle = "Lower-Body Finisher",
                    category = WorkoutStepCategory.BODYWEIGHT,
                    durationSeconds = 35 + workSecBoost,
                    targetRepsText = "${35 + workSecBoost}s Burn",
                    formCue = "Wide stance, toes angled out 30°, stay low and breathe steadily without bouncing."
                )
            }

            WorkoutSplitType.SATURDAY_FULL_CONDITIONING -> {
                val openerLaps = 3 + (blockOffset / 2) + levelBonus
                val finisherLaps = 3 + ((blockOffset + 1) / 3) + levelBonus
                targetLaps = openerLaps + finisherLaps

                steps += WorkoutStep(
                    id = "sat_opener",
                    title = "Conditioning Loop Opener",
                    subtitle = "200m Loop · Moderate-Brisk Jog",
                    category = WorkoutStepCategory.COMPOUND_LAPS,
                    durationSeconds = openerLaps * 90,
                    targetRepsText = "$openerLaps Laps (${openerLaps * 200}m)",
                    targetLaps = openerLaps,
                    formCue = "Settle into an athletic cadence; keep elbows bent at 90 degrees."
                )
                val pushupCue = if (fitnessLevel == FitnessLevel.BEGINNER) {
                    "Hands shoulder-width (use knees or elevated curb if needed); body moves in one straight line."
                } else {
                    "Chest within two inches of the ground, elbows tucked 45°, lock out smoothly."
                }
                steps += WorkoutStep(
                    id = "sat_pushups",
                    title = if (fitnessLevel == FitnessLevel.BEGINNER) "Modified or Full Push-Ups" else "Crisp Bodyweight Push-Ups",
                    subtitle = "Upper Body Push",
                    category = WorkoutStepCategory.BODYWEIGHT,
                    durationSeconds = 40 + (blockOffset * 2),
                    targetRepsText = "${10 + blockOffset + (levelBonus * 4)} Reps",
                    formCue = pushupCue
                )
                steps += restStep("sat_r1", restSec)
                steps += WorkoutStep(
                    id = "sat_burpees",
                    title = if (fitnessLevel == FitnessLevel.BEGINNER) "Step-Back Bodyweight Burpees" else "Full-Body Burpees",
                    subtitle = "Metabolic Conditioning",
                    category = WorkoutStepCategory.BODYWEIGHT,
                    durationSeconds = 40 + workSecBoost,
                    targetRepsText = "${8 + blockOffset + (levelBonus * 3)} Reps",
                    formCue = "Brace core before hands touch down; land softly on midfoot at the top."
                )
                steps += restStep("sat_r2", restSec)
                steps += WorkoutStep(
                    id = "sat_climbers",
                    title = "Mountain Climbers",
                    subtitle = "Cardio Core Drive",
                    category = WorkoutStepCategory.BODYWEIGHT,
                    durationSeconds = 35 + workSecBoost,
                    targetRepsText = "${35 + workSecBoost}s Pace",
                    formCue = "Keep hips level with shoulders and drive knees briskly toward chest without bouncing."
                )
                steps += restStep("sat_r3", restSec)
                steps += WorkoutStep(
                    id = "sat_plank",
                    title = "Shoulder-Tap Plank",
                    subtitle = "Anti-Rotation Finisher",
                    category = WorkoutStepCategory.BODYWEIGHT,
                    durationSeconds = 35 + workSecBoost,
                    targetRepsText = "${35 + workSecBoost}s Hold",
                    formCue = "Widen feet slightly and resist hip sway as each hand taps the opposite shoulder."
                )
                steps += WorkoutStep(
                    id = "sat_finisher",
                    title = "Compound Conditioning Finish",
                    subtitle = "200m Loop · Steady Burn",
                    category = WorkoutStepCategory.COMPOUND_LAPS,
                    durationSeconds = finisherLaps * 90,
                    targetRepsText = "$finisherLaps Laps (${finisherLaps * 200}m)",
                    targetLaps = finisherLaps,
                    formCue = "Smooth out your breathing on lap 1, then hold consistent splits through the final meter."
                )
            }

            WorkoutSplitType.SUNDAY_STEADY_MOBILITY -> {
                val steadyLaps = 6 + blockOffset + (levelBonus * 2)
                targetLaps = steadyLaps

                steps += WorkoutStep(
                    id = "sun_steady",
                    title = "Continuous Steady-State Compound Laps",
                    subtitle = "200m Loop · Aerobic Fat-Burn Zone",
                    category = WorkoutStepCategory.COMPOUND_LAPS,
                    durationSeconds = steadyLaps * 100,
                    targetRepsText = "$steadyLaps Laps (${steadyLaps * 200}m)",
                    targetLaps = steadyLaps,
                    formCue = "Conversational brisk walk-jog or steady jog; tap +1 Lap on every pass without stopping."
                )
                steps += WorkoutStep(
                    id = "sun_wgs",
                    title = "World's Greatest Stretch",
                    subtitle = "Hip Flexor & Thoracic Opener",
                    category = WorkoutStepCategory.MOBILITY,
                    durationSeconds = 60,
                    targetRepsText = "6 Slow Sides",
                    formCue = "Long lunge forward, drop inside elbow toward ankle, then reach skyward and follow with your eyes."
                )
                steps += WorkoutStep(
                    id = "sun_squat_hold",
                    title = "Deep Squat Mobility Pry",
                    subtitle = "Ankles, Hips & Lower Back",
                    category = WorkoutStepCategory.MOBILITY,
                    durationSeconds = 50,
                    targetRepsText = "50s Flow",
                    formCue = "Sink comfortably into a deep squat, gently press knees outward with elbows, keep chest lifted."
                )
                steps += WorkoutStep(
                    id = "sun_hamstring",
                    title = "Standing Hamstring & Calf Sweep",
                    subtitle = "Posterior Chain Release",
                    category = WorkoutStepCategory.MOBILITY,
                    durationSeconds = 50,
                    targetRepsText = "10 Sweeps",
                    formCue = "Point one heel forward with straight knee, hinge hips back smoothly, sweep fingertips past shin."
                )
                steps += WorkoutStep(
                    id = "sun_breath",
                    title = "Twilight Box Breathing Cool-Down",
                    subtitle = "Parasympathetic Recovery",
                    category = WorkoutStepCategory.MOBILITY,
                    durationSeconds = 60,
                    targetRepsText = "4-4-4-4 Cycles",
                    formCue = "Stand tall on the compound edge; inhale 4s, hold 4s, exhale 4s, hold 4s to drop heart rate."
                )
            }
        }

        val totalSeconds = steps.sumOf { it.durationSeconds }
        val durationMinutes = (totalSeconds / 60.0).roundToInt().coerceAtLeast(18)
        val distanceMeters = targetLaps * COMPOUND_LAP_METERS

        // Calorie estimate based on body mass, MET by split type, and duration
        val met = when (splitType) {
            WorkoutSplitType.MONDAY_ENDURANCE_CORE -> 6.8 + (blockOffset * 0.1)
            WorkoutSplitType.TUESDAY_HIIT_LOWER -> 8.2 + (blockOffset * 0.12)
            WorkoutSplitType.SATURDAY_FULL_CONDITIONING -> 8.0 + (blockOffset * 0.12)
            WorkoutSplitType.SUNDAY_STEADY_MOBILITY -> 5.8 + (blockOffset * 0.08)
        }
        val calories = ((met * 3.5 * userWeightKg / 200.0) * durationMinutes).roundToInt()

        val intensityNote = when {
            block <= 2 -> "Foundation Rhythm · Building 200m compound consistency"
            block <= 5 -> "Metabolic Base · Increasing lap volume every 4 weeks"
            block <= 9 -> "Fat-Loss Engine · Tighter interval rest & higher output"
            else -> "Peak Year-End Conditioning · Maximum sustainable bodyweight volume"
        }

        return EveningWorkoutPlan(
            splitType = splitType,
            weekNumber = weekNumber,
            blockNumber = block,
            totalDurationMinutes = durationMinutes,
            targetLaps = targetLaps,
            targetDistanceMeters = distanceMeters,
            estimatedCalories = calories,
            intensityNote = intensityNote,
            steps = steps
        )
    }

    private fun restStep(id: String, seconds: Int): WorkoutStep {
        return WorkoutStep(
            id = id,
            title = "Active Recovery Breath",
            subtitle = "Reset Posture & Hydrate",
            category = WorkoutStepCategory.REST,
            durationSeconds = seconds,
            targetRepsText = "${seconds}s Rest",
            formCue = "Shake out arms and legs, inhale slowly through your nose before the next set."
        )
    }
}
