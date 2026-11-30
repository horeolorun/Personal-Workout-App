package com.example

import com.example.domain.DateInfo
import com.example.domain.DaySlot
import com.example.domain.FitnessLevel
import com.example.domain.WorkoutEngine
import com.example.domain.WorkoutSplitType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkoutEngineTest {
    @Test
    fun fixedWeeklySchedule_onlyAllowsMonTueSatSun() {
        assertTrue(DaySlot.MONDAY.isTrainingDay)
        assertTrue(DaySlot.TUESDAY.isTrainingDay)
        assertFalse(DaySlot.WEDNESDAY.isTrainingDay)
        assertFalse(DaySlot.THURSDAY.isTrainingDay)
        assertFalse(DaySlot.FRIDAY.isTrainingDay)
        assertTrue(DaySlot.SATURDAY.isTrainingDay)
        assertTrue(DaySlot.SUNDAY.isTrainingDay)
    }

    @Test
    fun restDayCountdown_fromWednesday_targetsSaturdayEvening() {
        // 2026-12-02 is Wednesday
        val wednesdayMorning = DateInfo.fromYmd(2026, 12, 2).copy(hourOfDay = 10, minute = 30)
        assertEquals(DaySlot.WEDNESDAY, wednesdayMorning.daySlot)

        val countdown = WorkoutEngine.countdownToNextSession(wednesdayMorning)
        assertEquals(DaySlot.SATURDAY, countdown.nextSessionDay)
        assertEquals(3, countdown.days)
        assertEquals(8, countdown.hours)
    }

    @Test
    fun progression_scalesLapsAndDistanceEveryFourWeeks() {
        val week1 = WorkoutEngine.generateWorkout(
            splitType = WorkoutSplitType.SUNDAY_STEADY_MOBILITY,
            weekNumber = 1,
            fitnessLevel = FitnessLevel.BEGINNER,
            userWeightKg = 85.0
        )
        val week17 = WorkoutEngine.generateWorkout(
            splitType = WorkoutSplitType.SUNDAY_STEADY_MOBILITY,
            weekNumber = 17,
            fitnessLevel = FitnessLevel.BEGINNER,
            userWeightKg = 85.0
        )
        val week49 = WorkoutEngine.generateWorkout(
            splitType = WorkoutSplitType.SUNDAY_STEADY_MOBILITY,
            weekNumber = 49,
            fitnessLevel = FitnessLevel.BEGINNER,
            userWeightKg = 85.0
        )

        assertEquals(1, week1.blockNumber)
        assertEquals(5, week17.blockNumber)
        assertEquals(13, week49.blockNumber)

        assertTrue(week17.targetLaps > week1.targetLaps)
        assertTrue(week49.targetLaps > week17.targetLaps)
        assertEquals(week1.targetLaps * 200, week1.targetDistanceMeters)
        assertEquals(week49.targetLaps * 200, week49.targetDistanceMeters)
    }

    @Test
    fun baselineCalculations_bmiAndMilestonesAreAccurate() {
        val bmi = WorkoutEngine.calculateBmi(weightKg = 80.0, heightCm = 175.0)
        assertEquals(26.12, bmi.value, 0.05)
        assertEquals("Overweight", bmi.category)

        val rate = WorkoutEngine.calculateWeeklyLossRate(startWeightKg = 88.4, targetWeightKg = 72.8)
        assertEquals(0.30, rate, 0.01)

        val milestones = WorkoutEngine.calculateMilestones(startWeightKg = 88.0, targetWeightKg = 72.0)
        assertEquals(4, milestones.size)
        assertEquals(84.0, milestones[0].projectedWeightKg, 0.1) // Week 13
        assertEquals(80.0, milestones[1].projectedWeightKg, 0.1) // Week 26
        assertEquals(76.0, milestones[2].projectedWeightKg, 0.1) // Week 39
        assertEquals(72.0, milestones[3].projectedWeightKg, 0.1) // Week 52
    }
}
