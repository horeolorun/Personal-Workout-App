package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DailyActivityEntity
import com.example.data.HealthConnectAvailability
import com.example.data.HealthConnectManager
import com.example.data.HealthConnectSnapshot
import com.example.data.StrideDatabase
import com.example.data.StrideRepository
import com.example.data.UserProfileEntity
import com.example.data.WeightLogEntity
import com.example.data.WorkoutSessionEntity
import com.example.domain.BmiResult
import com.example.domain.CountdownResult
import com.example.domain.DateInfo
import com.example.domain.DaySlot
import com.example.domain.EveningWorkoutPlan
import com.example.domain.FitnessLevel
import com.example.domain.RestDayGuidance
import com.example.domain.WeekMilestone
import com.example.domain.WorkoutEngine
import com.example.domain.WorkoutSplitType
import com.example.domain.WorkoutStep
import com.example.domain.getWeekStartEpochDay
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

enum class ActivitySource {
    HEALTH_CONNECT,
    MANUAL_FALLBACK,
    PREVIEW_SAMPLE,
    NOT_CONNECTED
}

data class DailyActivityDisplay(
    val steps: Long = 0L,
    val activeCaloriesKcal: Int = 0,
    val totalCaloriesKcal: Int = 0,
    val heartRateBpm: Long? = null,
    val source: ActivitySource = ActivitySource.NOT_CONNECTED,
    val healthConnectAvailability: HealthConnectAvailability = HealthConnectAvailability.UNAVAILABLE,
    val hasHealthPermissions: Boolean = false
)

data class PlayerState(
    val plan: EveningWorkoutPlan,
    val currentStepIndex: Int = 0,
    val stepRemainingSeconds: Int = plan.steps.firstOrNull()?.durationSeconds ?: 0,
    val totalElapsedSeconds: Int = 0,
    val isRunning: Boolean = true,
    val lapsCompleted: Int = 0,
    val isSummaryVisible: Boolean = false,
    val soundCueEnabled: Boolean = true
) {
    val currentStep: WorkoutStep?
        get() = plan.steps.getOrNull(currentStepIndex)

    val progressFraction: Float
        get() = if (plan.steps.isEmpty()) 1f else {
            ((currentStepIndex + 1).toFloat() / plan.steps.size.toFloat()).coerceIn(0f, 1f)
        }

    val distanceMeters: Int
        get() = lapsCompleted * WorkoutEngine.COMPOUND_LAP_METERS

    val estimatedCaloriesLive: Int
        get() {
            val basePerMin = plan.estimatedCalories.toDouble() / plan.totalDurationMinutes.coerceAtLeast(1)
            val elapsedMins = (totalElapsedSeconds / 60.0).coerceAtLeast(1.0)
            val lapBonus = lapsCompleted * 11
            return ((basePerMin * elapsedMins * 0.65) + lapBonus).roundToInt().coerceAtLeast(lapsCompleted * 12)
        }
}

data class StrideUiState(
    val isLoading: Boolean = true,
    val profile: UserProfileEntity? = null,
    val fitnessLevel: FitnessLevel = FitnessLevel.BEGINNER,
    val today: DateInfo = DateInfo.now(),
    val programWeek: Int = 1,
    val blockNumber: Int = 1,
    val isWorkoutDay: Boolean = true,
    val todayCompleted: Boolean = false,
    val todayPlan: EveningWorkoutPlan? = null,
    val allSplitPlans: List<EveningWorkoutPlan> = emptyList(),
    val countdown: CountdownResult = WorkoutEngine.countdownToNextSession(DateInfo.now()),
    val restGuidance: RestDayGuidance = WorkoutEngine.restDayGuidance(85.0, DaySlot.WEDNESDAY, FitnessLevel.BEGINNER),
    val dailyActivity: DailyActivityDisplay = DailyActivityDisplay(),
    val bmi: BmiResult = BmiResult(25.0, "Healthy"),
    val weeklyTargetLossKg: Double = 0.25,
    val milestones: List<WeekMilestone> = emptyList(),
    val weightLogs: List<WeightLogEntity> = emptyList(),
    val workoutSessions: List<WorkoutSessionEntity> = emptyList(),
    val totalCompoundDistanceMeters: Int = 0,
    val totalCompoundLaps: Int = 0,
    val sessionsThisWeek: Int = 0,
    val weeklyStreakCount: Int = 0,
    val playerState: PlayerState? = null,
    val showBaselineSheet: Boolean = false,
    val baselineSheetResetMode: Boolean = false,
    val showWeighInDialog: Boolean = false,
    val showActivityDialog: Boolean = false,
    val statusBannerMessage: String? = null
)

class StrideViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = StrideRepository(
        StrideDatabase.getInstance(application).strideDao()
    )
    val healthConnectManager = HealthConnectManager(application)
    private val cueHelper = IntervalCueHelper(application)

    private val clockTicker = MutableStateFlow(DateInfo.now())
    private val playerStateFlow = MutableStateFlow<PlayerState?>(null)
    private val modalStateFlow = MutableStateFlow(ModalState())
    private val healthStateFlow = MutableStateFlow(HealthSyncState())
    private var timerJob: Job? = null

    private data class ModalState(
        val showBaselineSheet: Boolean = false,
        val baselineSheetResetMode: Boolean = false,
        val showWeighInDialog: Boolean = false,
        val showActivityDialog: Boolean = false,
        val statusBannerMessage: String? = null
    )

    private data class HealthSyncState(
        val availability: HealthConnectAvailability = HealthConnectAvailability.UNAVAILABLE,
        val hasPermissions: Boolean = false,
        val snapshot: HealthConnectSnapshot? = null
    )

    init {
        viewModelScope.launch {
            repository.ensureSeededPreviewIfEmpty()
            refreshHealthConnect()
        }
        viewModelScope.launch {
            while (true) {
                delay(30_000L)
                clockTicker.value = DateInfo.now()
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        cueHelper.release()
    }

    fun refreshHealthConnect() {
        viewModelScope.launch {
            val availability = healthConnectManager.checkAvailability()
            if (availability == HealthConnectAvailability.AVAILABLE) {
                val grantedCount = healthConnectManager.getGrantedPermissionCount()
                val hasPerms = grantedCount > 0
                val snapshot = if (hasPerms) {
                    healthConnectManager.readTodayMetrics().getOrNull()
                } else {
                    null
                }
                healthStateFlow.value = HealthSyncState(
                    availability = availability,
                    hasPermissions = hasPerms,
                    snapshot = snapshot
                )
            } else {
                healthStateFlow.value = HealthSyncState(
                    availability = availability,
                    hasPermissions = false,
                    snapshot = null
                )
            }
        }
    }

    fun onHealthPermissionsResult(granted: Set<String>) {
        viewModelScope.launch {
            refreshHealthConnect()
            val message = if (granted.isNotEmpty()) {
                "Health Connect synced"
            } else {
                "Manual fallback ready"
            }
            modalStateFlow.update { it.copy(statusBannerMessage = message) }
        }
    }

    private data class CoreRecordsBundle(
        val profile: UserProfileEntity?,
        val weights: List<WeightLogEntity>,
        val sessions: List<WorkoutSessionEntity>,
        val dailyActivities: List<DailyActivityEntity>
    )

    private val coreRecordsFlow = combine(
        repository.profileFlow,
        repository.weightLogsFlow,
        repository.workoutSessionsFlow,
        repository.dailyActivitiesFlow
    ) { profile, weights, sessions, activities ->
        CoreRecordsBundle(profile, weights, sessions, activities)
    }

    val uiState: StateFlow<StrideUiState> = combine(
        coreRecordsFlow,
        clockTicker,
        playerStateFlow,
        modalStateFlow,
        healthStateFlow
    ) { core, now, player, modal, health ->
        val profile = core.profile
        if (profile == null) {
            StrideUiState(isLoading = true)
        } else {
            val level = runCatching { FitnessLevel.valueOf(profile.fitnessLevelName) }
                .getOrDefault(FitnessLevel.BEGINNER)
            val week = WorkoutEngine.currentProgramWeek(profile.startDateEpochDay, now.epochDay)
            val block = WorkoutEngine.blockForWeek(week)
            val todaySplit = WorkoutSplitType.forDaySlot(now.daySlot)
            val todayPlan = todaySplit?.let {
                WorkoutEngine.generateWorkout(it, week, level, profile.currentWeightKg)
            }
            val allPlans = WorkoutSplitType.entries.map { split ->
                WorkoutEngine.generateWorkout(split, week, level, profile.currentWeightKg)
            }
            val todayDone = core.sessions.any { it.dateEpochDay == now.epochDay }
            val weekStart = getWeekStartEpochDay(now)
            val sessionsThisWeek = core.sessions
                .filter { it.dateEpochDay in weekStart..(weekStart + 6) }
                .distinctBy { it.dateEpochDay }
                .size

            val activeWeeks = computeConsistencyStreak(core.sessions, weekStart)
            val totalLaps = core.sessions.sumOf { it.lapsCompleted }
            val totalMeters = core.sessions.sumOf { it.distanceMeters }

            val todayManual = core.dailyActivities.firstOrNull { it.dateEpochDay == now.epochDay }
            val dailyActivity = resolveDailyActivity(
                health = health,
                manual = todayManual,
                isPreview = profile.isSeededPreview
            )

            StrideUiState(
                isLoading = false,
                profile = profile,
                fitnessLevel = level,
                today = now,
                programWeek = week,
                blockNumber = block,
                isWorkoutDay = now.daySlot.isTrainingDay,
                todayCompleted = todayDone,
                todayPlan = todayPlan,
                allSplitPlans = allPlans,
                countdown = WorkoutEngine.countdownToNextSession(now),
                restGuidance = WorkoutEngine.restDayGuidance(profile.currentWeightKg, now.daySlot, level),
                dailyActivity = dailyActivity,
                bmi = WorkoutEngine.calculateBmi(profile.currentWeightKg, profile.heightCm.toDouble()),
                weeklyTargetLossKg = WorkoutEngine.calculateWeeklyLossRate(profile.startWeightKg, profile.targetWeightKg),
                milestones = WorkoutEngine.calculateMilestones(profile.startWeightKg, profile.targetWeightKg),
                weightLogs = core.weights,
                workoutSessions = core.sessions,
                totalCompoundDistanceMeters = totalMeters,
                totalCompoundLaps = totalLaps,
                sessionsThisWeek = sessionsThisWeek,
                weeklyStreakCount = activeWeeks,
                playerState = player,
                showBaselineSheet = modal.showBaselineSheet,
                baselineSheetResetMode = modal.baselineSheetResetMode,
                showWeighInDialog = modal.showWeighInDialog,
                showActivityDialog = modal.showActivityDialog,
                statusBannerMessage = modal.statusBannerMessage
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = StrideUiState(isLoading = true)
    )

    private fun resolveDailyActivity(
        health: HealthSyncState,
        manual: DailyActivityEntity?,
        isPreview: Boolean
    ): DailyActivityDisplay {
        val hcSnap = health.snapshot
        return when {
            health.availability == HealthConnectAvailability.AVAILABLE && health.hasPermissions && hcSnap != null -> {
                // If manual fallback was entered today and HC returned 0, allow manual fallback to still show if non-zero
                if (hcSnap.steps == 0L && hcSnap.activeCaloriesKcal == 0 && manual != null && manual.isManualEntry) {
                    DailyActivityDisplay(
                        steps = manual.steps,
                        activeCaloriesKcal = manual.activeCaloriesKcal,
                        totalCaloriesKcal = manual.totalCaloriesKcal,
                        heartRateBpm = hcSnap.latestHeartRateBpm ?: manual.heartRateBpm,
                        source = ActivitySource.MANUAL_FALLBACK,
                        healthConnectAvailability = health.availability,
                        hasHealthPermissions = true
                    )
                } else {
                    DailyActivityDisplay(
                        steps = hcSnap.steps,
                        activeCaloriesKcal = hcSnap.activeCaloriesKcal,
                        totalCaloriesKcal = hcSnap.totalCaloriesKcal,
                        heartRateBpm = hcSnap.latestHeartRateBpm,
                        source = ActivitySource.HEALTH_CONNECT,
                        healthConnectAvailability = health.availability,
                        hasHealthPermissions = true
                    )
                }
            }
            manual != null -> {
                DailyActivityDisplay(
                    steps = manual.steps,
                    activeCaloriesKcal = manual.activeCaloriesKcal,
                    totalCaloriesKcal = manual.totalCaloriesKcal,
                    heartRateBpm = manual.heartRateBpm,
                    source = if (!manual.isManualEntry && isPreview) ActivitySource.PREVIEW_SAMPLE else ActivitySource.MANUAL_FALLBACK,
                    healthConnectAvailability = health.availability,
                    hasHealthPermissions = health.hasPermissions
                )
            }
            else -> {
                DailyActivityDisplay(
                    steps = 0L,
                    activeCaloriesKcal = 0,
                    totalCaloriesKcal = 0,
                    heartRateBpm = null,
                    source = ActivitySource.NOT_CONNECTED,
                    healthConnectAvailability = health.availability,
                    hasHealthPermissions = health.hasPermissions
                )
            }
        }
    }

    private fun computeConsistencyStreak(
        sessions: List<WorkoutSessionEntity>,
        currentWeekStart: Long
    ): Int {
        if (sessions.isEmpty()) return 0
        val countsByWeek = sessions.groupBy { session ->
            val offset = ((session.dateEpochDay - currentWeekStart) / 7.0)
            kotlin.math.floor(offset).toInt()
        }.mapValues { (_, list) -> list.distinctBy { it.dateEpochDay }.size }

        var streak = 0
        if ((countsByWeek[0] ?: 0) > 0) streak++
        var weekIdx = -1
        while (weekIdx >= -52) {
            val count = countsByWeek[weekIdx] ?: 0
            if (count >= 3) {
                streak++
                weekIdx--
            } else {
                break
            }
        }
        return streak
    }

    fun openBaselineSheet(resetMode: Boolean) {
        modalStateFlow.update {
            it.copy(showBaselineSheet = true, baselineSheetResetMode = resetMode)
        }
    }

    fun dismissBaselineSheet() {
        modalStateFlow.update {
            it.copy(showBaselineSheet = false, baselineSheetResetMode = false)
        }
    }

    fun openWeighInDialog() {
        modalStateFlow.update { it.copy(showWeighInDialog = true) }
    }

    fun dismissWeighInDialog() {
        modalStateFlow.update { it.copy(showWeighInDialog = false) }
    }

    fun openActivityDialog() {
        modalStateFlow.update { it.copy(showActivityDialog = true) }
    }

    fun dismissActivityDialog() {
        modalStateFlow.update { it.copy(showActivityDialog = false) }
    }

    fun clearStatusMessage() {
        modalStateFlow.update { it.copy(statusBannerMessage = null) }
    }

    fun saveManualActivity(steps: Long, activeKcal: Int) {
        val todayEpoch = DateInfo.now().epochDay
        viewModelScope.launch {
            repository.saveManualDailyActivity(todayEpoch, steps, activeKcal)
            modalStateFlow.update {
                it.copy(
                    showActivityDialog = false,
                    statusBannerMessage = "Activity saved"
                )
            }
        }
    }

    fun saveBaseline(
        weightKg: Double,
        targetWeightKg: Double,
        heightCm: Int,
        age: Int,
        fitnessLevel: FitnessLevel,
        startDateEpochDay: Long,
        resetAllSampleData: Boolean
    ) {
        viewModelScope.launch {
            if (resetAllSampleData) {
                repository.resetAndStartPersonalPlan(
                    todayWeightKg = weightKg,
                    targetWeightKg = targetWeightKg,
                    heightCm = heightCm,
                    age = age,
                    fitnessLevel = fitnessLevel,
                    startDateEpochDay = startDateEpochDay
                )
                modalStateFlow.update {
                    it.copy(
                        showBaselineSheet = false,
                        baselineSheetResetMode = false,
                        statusBannerMessage = "Personal plan ready"
                    )
                }
            } else {
                repository.saveUpdatedProfile(
                    currentWeightKg = weightKg,
                    targetWeightKg = targetWeightKg,
                    heightCm = heightCm,
                    age = age,
                    fitnessLevel = fitnessLevel,
                    startDateEpochDay = startDateEpochDay
                )
                modalStateFlow.update {
                    it.copy(
                        showBaselineSheet = false,
                        baselineSheetResetMode = false,
                        statusBannerMessage = "Baseline updated"
                    )
                }
            }
        }
    }

    fun logWeight(weightKg: Double, note: String) {
        val todayEpoch = DateInfo.now().epochDay
        viewModelScope.launch {
            repository.logWeight(todayEpoch, weightKg, note)
            modalStateFlow.update {
                it.copy(
                    showWeighInDialog = false,
                    statusBannerMessage = "Logged ${String.format(java.util.Locale.US, "%.1f", weightKg)} kg"
                )
            }
        }
    }

    fun deleteWeightLog(id: Long) {
        viewModelScope.launch {
            repository.deleteWeightLog(id)
        }
    }

    fun startWorkout(plan: EveningWorkoutPlan) {
        timerJob?.cancel()
        val initialStep = plan.steps.firstOrNull()
        playerStateFlow.value = PlayerState(
            plan = plan,
            currentStepIndex = 0,
            stepRemainingSeconds = initialStep?.durationSeconds ?: 0,
            totalElapsedSeconds = 0,
            isRunning = true,
            lapsCompleted = 0,
            isSummaryVisible = false,
            soundCueEnabled = true
        )
        cueHelper.playStepTransitionCue(soundEnabled = true)
        startTimerLoop()
    }

    private fun startTimerLoop() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val current = playerStateFlow.value ?: break
                if (!current.isRunning || current.isSummaryVisible) continue

                if (current.stepRemainingSeconds > 1) {
                    playerStateFlow.value = current.copy(
                        stepRemainingSeconds = current.stepRemainingSeconds - 1,
                        totalElapsedSeconds = current.totalElapsedSeconds + 1
                    )
                } else {
                    val nextIdx = current.currentStepIndex + 1
                    if (nextIdx < current.plan.steps.size) {
                        val nextStep = current.plan.steps[nextIdx]
                        cueHelper.playStepTransitionCue(current.soundCueEnabled)
                        playerStateFlow.value = current.copy(
                            currentStepIndex = nextIdx,
                            stepRemainingSeconds = nextStep.durationSeconds,
                            totalElapsedSeconds = current.totalElapsedSeconds + 1
                        )
                    } else {
                        cueHelper.playCompleteCue(current.soundCueEnabled)
                        playerStateFlow.value = current.copy(
                            stepRemainingSeconds = 0,
                            totalElapsedSeconds = current.totalElapsedSeconds + 1,
                            isRunning = false,
                            isSummaryVisible = true
                        )
                    }
                }
            }
        }
    }

    fun togglePlayPause() {
        playerStateFlow.update { state ->
            state?.copy(isRunning = !state.isRunning)
        }
    }

    fun toggleSoundCue() {
        playerStateFlow.update { state ->
            state?.copy(soundCueEnabled = !state.soundCueEnabled)
        }
    }

    fun nextStep() {
        playerStateFlow.update { current ->
            if (current == null) return@update null
            val nextIdx = current.currentStepIndex + 1
            if (nextIdx < current.plan.steps.size) {
                cueHelper.playStepTransitionCue(current.soundCueEnabled)
                current.copy(
                    currentStepIndex = nextIdx,
                    stepRemainingSeconds = current.plan.steps[nextIdx].durationSeconds
                )
            } else {
                cueHelper.playCompleteCue(current.soundCueEnabled)
                current.copy(
                    isRunning = false,
                    isSummaryVisible = true
                )
            }
        }
    }

    fun previousStep() {
        playerStateFlow.update { current ->
            if (current == null) return@update null
            val prevIdx = (current.currentStepIndex - 1).coerceAtLeast(0)
            current.copy(
                currentStepIndex = prevIdx,
                stepRemainingSeconds = current.plan.steps[prevIdx].durationSeconds,
                isSummaryVisible = false
            )
        }
    }

    fun addSecondsToStep(extraSeconds: Int = 15) {
        playerStateFlow.update { current ->
            current?.copy(stepRemainingSeconds = current.stepRemainingSeconds + extraSeconds)
        }
    }

    fun incrementLap() {
        playerStateFlow.update { current ->
            if (current == null) return@update null
            cueHelper.playLapTapCue(current.soundCueEnabled)
            current.copy(lapsCompleted = current.lapsCompleted + 1)
        }
    }

    fun decrementLap() {
        playerStateFlow.update { current ->
            current?.copy(lapsCompleted = (current.lapsCompleted - 1).coerceAtLeast(0))
        }
    }

    fun finishWorkoutToSummary() {
        playerStateFlow.update { current ->
            if (current == null) return@update null
            cueHelper.playCompleteCue(current.soundCueEnabled)
            current.copy(isRunning = false, isSummaryVisible = true)
        }
    }

    fun saveAndCloseWorkout() {
        val player = playerStateFlow.value ?: return
        timerJob?.cancel()
        val elapsedMinutes = ((player.totalElapsedSeconds / 60.0).roundToInt())
            .coerceAtLeast(if (player.lapsCompleted > 0) 5 else player.plan.totalDurationMinutes / 2)
        val calories = player.estimatedCaloriesLive.coerceAtLeast(40)
        val todayEpoch = DateInfo.now().epochDay

        viewModelScope.launch {
            repository.recordWorkoutSession(
                dateEpochDay = todayEpoch,
                splitType = player.plan.splitType,
                weekNumber = player.plan.weekNumber,
                blockNumber = player.plan.blockNumber,
                durationMinutes = elapsedMinutes,
                lapsCompleted = player.lapsCompleted,
                estimatedCalories = calories
            )
            playerStateFlow.value = null
            modalStateFlow.update {
                it.copy(
                    statusBannerMessage = "Saved · ${player.lapsCompleted} laps (${player.distanceMeters}m)"
                )
            }
        }
    }

    fun discardWorkoutPlayer() {
        timerJob?.cancel()
        playerStateFlow.value = null
    }

    fun generateBackupJson(onResult: (Result<String>) -> Unit) {
        viewModelScope.launch {
            val res = runCatching { repository.exportBackupJson() }
            onResult(res)
        }
    }

    fun restoreFromBackupJson(rawJson: String) {
        viewModelScope.launch {
            val res = repository.importBackupJson(rawJson)
            res.onSuccess { count ->
                modalStateFlow.update {
                    it.copy(statusBannerMessage = "Restored $count records")
                }
            }.onFailure { err ->
                modalStateFlow.update {
                    it.copy(statusBannerMessage = "Import failed: ${err.message ?: "Invalid JSON"}")
                }
            }
        }
    }

    fun showStatus(message: String) {
        modalStateFlow.update { it.copy(statusBannerMessage = message) }
    }
}
