package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface StrideDao {
    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun observeProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 1")
    suspend fun getProfileOnce(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfileEntity)

    @Query("SELECT * FROM weight_logs ORDER BY dateEpochDay ASC, id ASC")
    fun observeWeightLogs(): Flow<List<WeightLogEntity>>

    @Query("SELECT * FROM weight_logs ORDER BY dateEpochDay ASC, id ASC")
    suspend fun getWeightLogsOnce(): List<WeightLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeightLog(log: WeightLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeightLogs(logs: List<WeightLogEntity>)

    @Query("DELETE FROM weight_logs WHERE id = :id")
    suspend fun deleteWeightLogById(id: Long)

    @Query("DELETE FROM weight_logs")
    suspend fun clearWeightLogs()

    @Query("SELECT * FROM workout_sessions ORDER BY completedAtMillis DESC")
    fun observeWorkoutSessions(): Flow<List<WorkoutSessionEntity>>

    @Query("SELECT * FROM workout_sessions ORDER BY completedAtMillis DESC")
    suspend fun getWorkoutSessionsOnce(): List<WorkoutSessionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkoutSession(session: WorkoutSessionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkoutSessions(sessions: List<WorkoutSessionEntity>)

    @Query("DELETE FROM workout_sessions")
    suspend fun clearWorkoutSessions()

    @Query("SELECT * FROM daily_activity ORDER BY dateEpochDay DESC")
    fun observeDailyActivities(): Flow<List<DailyActivityEntity>>

    @Query("SELECT * FROM daily_activity ORDER BY dateEpochDay DESC")
    suspend fun getDailyActivitiesOnce(): List<DailyActivityEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyActivity(activity: DailyActivityEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyActivities(activities: List<DailyActivityEntity>)

    @Query("DELETE FROM daily_activity")
    suspend fun clearDailyActivities()

    @Transaction
    suspend fun replaceAllData(
        profile: UserProfileEntity,
        weightLogs: List<WeightLogEntity>,
        workoutSessions: List<WorkoutSessionEntity>,
        dailyActivities: List<DailyActivityEntity> = emptyList()
    ) {
        clearWeightLogs()
        clearWorkoutSessions()
        clearDailyActivities()
        upsertProfile(profile)
        if (weightLogs.isNotEmpty()) insertWeightLogs(weightLogs)
        if (workoutSessions.isNotEmpty()) insertWorkoutSessions(workoutSessions)
        if (dailyActivities.isNotEmpty()) insertDailyActivities(dailyActivities)
    }
}
