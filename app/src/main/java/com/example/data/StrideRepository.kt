package com.example.data

import com.example.domain.DateInfo
import com.example.domain.FitnessLevel
import com.example.domain.WorkoutSplitType
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import java.util.concurrent.TimeUnit

class StrideRepository(
    private val dao: StrideDao
) {
    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val backupAdapter = moshi.adapter(StrideBackupDto::class.java).indent("  ")

    val profileFlow: Flow<UserProfileEntity?> = dao.observeProfile()
    val weightLogsFlow: Flow<List<WeightLogEntity>> = dao.observeWeightLogs()
    val workoutSessionsFlow: Flow<List<WorkoutSessionEntity>> = dao.observeWorkoutSessions()
    val dailyActivitiesFlow: Flow<List<DailyActivityEntity>> = dao.observeDailyActivities()

    suspend fun ensureSeededPreviewIfEmpty() {
        if (dao.getProfileOnce() != null) return

        val today = DateInfo.now()
        val startEpoch = today.epochDay - 7
        val nowMillis = System.currentTimeMillis()

        val seededProfile = UserProfileEntity(
            id = 1,
            startWeightKg = 88.4,
            currentWeightKg = 87.6,
            targetWeightKg = 74.0,
            heightCm = 176,
            age = 31,
            fitnessLevelName = FitnessLevel.BEGINNER.name,
            startDateEpochDay = startEpoch,
            isSeededPreview = true
        )

        val seededWeights = listOf(
            WeightLogEntity(
                dateEpochDay = startEpoch,
                weightKg = 88.4,
                note = "Day 1 baseline"
            ),
            WeightLogEntity(
                dateEpochDay = today.epochDay - 1,
                weightKg = 87.6,
                note = "Week 1 check-in"
            )
        )

        val seededWorkouts = listOf(
            WorkoutSessionEntity(
                dateEpochDay = today.epochDay - 2,
                completedAtMillis = nowMillis - TimeUnit.DAYS.toMillis(2),
                splitName = WorkoutSplitType.SATURDAY_FULL_CONDITIONING.name,
                workoutTitle = WorkoutSplitType.SATURDAY_FULL_CONDITIONING.shortTitle,
                weekNumber = 1,
                blockNumber = 1,
                durationMinutes = 24,
                lapsCompleted = 6,
                distanceMeters = 1200,
                estimatedCalories = 258
            ),
            WorkoutSessionEntity(
                dateEpochDay = today.epochDay - 1,
                completedAtMillis = nowMillis - TimeUnit.DAYS.toMillis(1),
                splitName = WorkoutSplitType.SUNDAY_STEADY_MOBILITY.name,
                workoutTitle = WorkoutSplitType.SUNDAY_STEADY_MOBILITY.shortTitle,
                weekNumber = 1,
                blockNumber = 1,
                durationMinutes = 26,
                lapsCompleted = 8,
                distanceMeters = 1600,
                estimatedCalories = 212
            )
        )

        val seededActivity = listOf(
            DailyActivityEntity(
                dateEpochDay = today.epochDay,
                steps = 5840L,
                activeCaloriesKcal = 235,
                totalCaloriesKcal = 1840,
                heartRateBpm = 72L,
                isManualEntry = false
            )
        )

        dao.replaceAllData(
            profile = seededProfile,
            weightLogs = seededWeights,
            workoutSessions = seededWorkouts,
            dailyActivities = seededActivity
        )
    }

    suspend fun saveUpdatedProfile(
        currentWeightKg: Double,
        targetWeightKg: Double,
        heightCm: Int,
        age: Int,
        fitnessLevel: FitnessLevel,
        startDateEpochDay: Long
    ) {
        val existing = dao.getProfileOnce()
        val startWeight = if (existing == null || existing.isSeededPreview) {
            currentWeightKg
        } else {
            existing.startWeightKg
        }
        dao.upsertProfile(
            UserProfileEntity(
                id = 1,
                startWeightKg = startWeight,
                currentWeightKg = currentWeightKg,
                targetWeightKg = targetWeightKg,
                heightCm = heightCm,
                age = age,
                fitnessLevelName = fitnessLevel.name,
                startDateEpochDay = startDateEpochDay,
                isSeededPreview = false
            )
        )
    }

    suspend fun resetAndStartPersonalPlan(
        todayWeightKg: Double,
        targetWeightKg: Double,
        heightCm: Int,
        age: Int,
        fitnessLevel: FitnessLevel,
        startDateEpochDay: Long
    ) {
        val profile = UserProfileEntity(
            id = 1,
            startWeightKg = todayWeightKg,
            currentWeightKg = todayWeightKg,
            targetWeightKg = targetWeightKg,
            heightCm = heightCm,
            age = age,
            fitnessLevelName = fitnessLevel.name,
            startDateEpochDay = startDateEpochDay,
            isSeededPreview = false
        )
        val initialLog = WeightLogEntity(
            dateEpochDay = startDateEpochDay,
            weightKg = todayWeightKg,
            note = "Day 1 baseline"
        )
        dao.replaceAllData(
            profile = profile,
            weightLogs = listOf(initialLog),
            workoutSessions = emptyList(),
            dailyActivities = emptyList()
        )
    }

    suspend fun logWeight(dateEpochDay: Long, weightKg: Double, note: String) {
        dao.insertWeightLog(
            WeightLogEntity(
                dateEpochDay = dateEpochDay,
                weightKg = weightKg,
                note = note.trim()
            )
        )
        val profile = dao.getProfileOnce()
        if (profile != null) {
            dao.upsertProfile(profile.copy(currentWeightKg = weightKg, isSeededPreview = false))
        }
    }

    suspend fun deleteWeightLog(id: Long) {
        dao.deleteWeightLogById(id)
    }

    suspend fun saveManualDailyActivity(
        dateEpochDay: Long,
        steps: Long,
        activeCaloriesKcal: Int
    ) {
        dao.upsertDailyActivity(
            DailyActivityEntity(
                dateEpochDay = dateEpochDay,
                steps = steps.coerceAtLeast(0L),
                activeCaloriesKcal = activeCaloriesKcal.coerceAtLeast(0),
                totalCaloriesKcal = 0,
                heartRateBpm = null,
                isManualEntry = true
            )
        )
    }

    suspend fun recordWorkoutSession(
        dateEpochDay: Long,
        splitType: WorkoutSplitType,
        weekNumber: Int,
        blockNumber: Int,
        durationMinutes: Int,
        lapsCompleted: Int,
        estimatedCalories: Int
    ) {
        dao.insertWorkoutSession(
            WorkoutSessionEntity(
                dateEpochDay = dateEpochDay,
                completedAtMillis = System.currentTimeMillis(),
                splitName = splitType.name,
                workoutTitle = splitType.shortTitle,
                weekNumber = weekNumber,
                blockNumber = blockNumber,
                durationMinutes = durationMinutes.coerceAtLeast(1),
                lapsCompleted = lapsCompleted.coerceAtLeast(0),
                distanceMeters = lapsCompleted.coerceAtLeast(0) * 200,
                estimatedCalories = estimatedCalories.coerceAtLeast(0)
            )
        )
    }

    suspend fun exportBackupJson(): String {
        val profile = dao.getProfileOnce()
            ?: error("No profile available to export")
        val weights = dao.getWeightLogsOnce()
        val sessions = dao.getWorkoutSessionsOnce()
        val activities = dao.getDailyActivitiesOnce()
        val dto = StrideBackupDto(
            schemaVersion = 2,
            exportedAtMillis = System.currentTimeMillis(),
            profile = UserProfileDto(
                startWeightKg = profile.startWeightKg,
                currentWeightKg = profile.currentWeightKg,
                targetWeightKg = profile.targetWeightKg,
                heightCm = profile.heightCm,
                age = profile.age,
                fitnessLevelName = profile.fitnessLevelName,
                startDateEpochDay = profile.startDateEpochDay,
                isSeededPreview = profile.isSeededPreview
            ),
            weightLogs = weights.map {
                WeightLogDto(
                    dateEpochDay = it.dateEpochDay,
                    weightKg = it.weightKg,
                    note = it.note
                )
            },
            workoutSessions = sessions.map {
                WorkoutSessionDto(
                    dateEpochDay = it.dateEpochDay,
                    completedAtMillis = it.completedAtMillis,
                    splitName = it.splitName,
                    workoutTitle = it.workoutTitle,
                    weekNumber = it.weekNumber,
                    blockNumber = it.blockNumber,
                    durationMinutes = it.durationMinutes,
                    lapsCompleted = it.lapsCompleted,
                    distanceMeters = it.distanceMeters,
                    estimatedCalories = it.estimatedCalories
                )
            },
            dailyActivities = activities.map {
                DailyActivityDto(
                    dateEpochDay = it.dateEpochDay,
                    steps = it.steps,
                    activeCaloriesKcal = it.activeCaloriesKcal,
                    totalCaloriesKcal = it.totalCaloriesKcal,
                    heartRateBpm = it.heartRateBpm,
                    isManualEntry = it.isManualEntry
                )
            }
        )
        return backupAdapter.toJson(dto)
    }

    suspend fun importBackupJson(rawJson: String): Result<Int> {
        return runCatching {
            val dto = backupAdapter.fromJson(rawJson)
                ?: throw IllegalArgumentException("Invalid backup JSON format")
            val validLevel = runCatching {
                FitnessLevel.valueOf(dto.profile.fitnessLevelName)
            }.getOrDefault(FitnessLevel.BEGINNER)

            val profile = UserProfileEntity(
                id = 1,
                startWeightKg = dto.profile.startWeightKg.coerceIn(30.0, 300.0),
                currentWeightKg = dto.profile.currentWeightKg.coerceIn(30.0, 300.0),
                targetWeightKg = dto.profile.targetWeightKg.coerceIn(30.0, 300.0),
                heightCm = dto.profile.heightCm.coerceIn(120, 230),
                age = dto.profile.age.coerceIn(13, 100),
                fitnessLevelName = validLevel.name,
                startDateEpochDay = dto.profile.startDateEpochDay,
                isSeededPreview = false
            )
            val logs = dto.weightLogs.map {
                WeightLogEntity(
                    dateEpochDay = it.dateEpochDay,
                    weightKg = it.weightKg.coerceIn(30.0, 300.0),
                    note = it.note.take(120)
                )
            }
            val sessions = dto.workoutSessions.map {
                WorkoutSessionEntity(
                    dateEpochDay = it.dateEpochDay,
                    completedAtMillis = it.completedAtMillis,
                    splitName = it.splitName,
                    workoutTitle = it.workoutTitle,
                    weekNumber = it.weekNumber.coerceIn(1, 52),
                    blockNumber = it.blockNumber.coerceIn(1, 13),
                    durationMinutes = it.durationMinutes.coerceIn(1, 300),
                    lapsCompleted = it.lapsCompleted.coerceIn(0, 200),
                    distanceMeters = it.lapsCompleted.coerceIn(0, 200) * 200,
                    estimatedCalories = it.estimatedCalories.coerceIn(0, 5000)
                )
            }
            val activities = dto.dailyActivities.map {
                DailyActivityEntity(
                    dateEpochDay = it.dateEpochDay,
                    steps = it.steps.coerceAtLeast(0L),
                    activeCaloriesKcal = it.activeCaloriesKcal.coerceAtLeast(0),
                    totalCaloriesKcal = it.totalCaloriesKcal.coerceAtLeast(0),
                    heartRateBpm = it.heartRateBpm,
                    isManualEntry = it.isManualEntry
                )
            }
            dao.replaceAllData(profile, logs, sessions, activities)
            logs.size + sessions.size
        }
    }
}
