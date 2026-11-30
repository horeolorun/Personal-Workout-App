package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.squareup.moshi.JsonClass

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val startWeightKg: Double,
    val currentWeightKg: Double,
    val targetWeightKg: Double,
    val heightCm: Int,
    val age: Int,
    val fitnessLevelName: String,
    val startDateEpochDay: Long,
    val isSeededPreview: Boolean
)

@Entity(tableName = "weight_logs")
data class WeightLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateEpochDay: Long,
    val weightKg: Double,
    val note: String = ""
)

@Entity(tableName = "workout_sessions")
data class WorkoutSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateEpochDay: Long,
    val completedAtMillis: Long,
    val splitName: String,
    val workoutTitle: String,
    val weekNumber: Int,
    val blockNumber: Int,
    val durationMinutes: Int,
    val lapsCompleted: Int,
    val distanceMeters: Int,
    val estimatedCalories: Int
)

@Entity(tableName = "daily_activity")
data class DailyActivityEntity(
    @PrimaryKey val dateEpochDay: Long,
    val steps: Long,
    val activeCaloriesKcal: Int,
    val totalCaloriesKcal: Int = 0,
    val heartRateBpm: Long? = null,
    val isManualEntry: Boolean = true
)

@JsonClass(generateAdapter = true)
data class StrideBackupDto(
    val schemaVersion: Int = 2,
    val exportedAtMillis: Long,
    val profile: UserProfileDto,
    val weightLogs: List<WeightLogDto>,
    val workoutSessions: List<WorkoutSessionDto>,
    val dailyActivities: List<DailyActivityDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class UserProfileDto(
    val startWeightKg: Double,
    val currentWeightKg: Double,
    val targetWeightKg: Double,
    val heightCm: Int,
    val age: Int,
    val fitnessLevelName: String,
    val startDateEpochDay: Long,
    val isSeededPreview: Boolean
)

@JsonClass(generateAdapter = true)
data class WeightLogDto(
    val dateEpochDay: Long,
    val weightKg: Double,
    val note: String = ""
)

@JsonClass(generateAdapter = true)
data class WorkoutSessionDto(
    val dateEpochDay: Long,
    val completedAtMillis: Long,
    val splitName: String,
    val workoutTitle: String,
    val weekNumber: Int,
    val blockNumber: Int,
    val durationMinutes: Int,
    val lapsCompleted: Int,
    val distanceMeters: Int,
    val estimatedCalories: Int
)

@JsonClass(generateAdapter = true)
data class DailyActivityDto(
    val dateEpochDay: Long,
    val steps: Long,
    val activeCaloriesKcal: Int,
    val totalCaloriesKcal: Int = 0,
    val heartRateBpm: Long? = null,
    val isManualEntry: Boolean = true
)
