package com.example.data

import android.content.Context
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.ActiveCaloriesBurnedRecord
import androidx.health.connect.client.records.HeartRateRecord
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.records.TotalCaloriesBurnedRecord
import androidx.health.connect.client.request.AggregateRequest
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.roundToInt

enum class HealthConnectAvailability {
    AVAILABLE,
    UPDATE_REQUIRED,
    UNAVAILABLE
}

data class HealthConnectSnapshot(
    val steps: Long = 0L,
    val activeCaloriesKcal: Int = 0,
    val totalCaloriesKcal: Int = 0,
    val avgHeartRateBpm: Long? = null,
    val latestHeartRateBpm: Long? = null
)

class HealthConnectManager(private val context: Context) {

    val requiredPermissions: Set<String> = setOf(
        HealthPermission.getReadPermission(StepsRecord::class),
        HealthPermission.getReadPermission(ActiveCaloriesBurnedRecord::class),
        HealthPermission.getReadPermission(TotalCaloriesBurnedRecord::class),
        HealthPermission.getReadPermission(HeartRateRecord::class)
    )

    fun checkAvailability(): HealthConnectAvailability {
        return when (HealthConnectClient.getSdkStatus(context)) {
            HealthConnectClient.SDK_AVAILABLE -> HealthConnectAvailability.AVAILABLE
            HealthConnectClient.SDK_UNAVAILABLE_PROVIDER_UPDATE_REQUIRED ->
                HealthConnectAvailability.UPDATE_REQUIRED
            else -> HealthConnectAvailability.UNAVAILABLE
        }
    }

    private fun getClientOrNull(): HealthConnectClient? {
        return if (checkAvailability() == HealthConnectAvailability.AVAILABLE) {
            runCatching { HealthConnectClient.getOrCreate(context) }.getOrNull()
        } else {
            null
        }
    }

    suspend fun hasAllPermissions(): Boolean {
        val client = getClientOrNull() ?: return false
        return runCatching {
            val granted = client.permissionController.getGrantedPermissions()
            granted.containsAll(requiredPermissions)
        }.getOrDefault(false)
    }

    suspend fun getGrantedPermissionCount(): Int {
        val client = getClientOrNull() ?: return 0
        return runCatching {
            val granted = client.permissionController.getGrantedPermissions()
            requiredPermissions.count { it in granted }
        }.getOrDefault(0)
    }

    suspend fun readTodayMetrics(): Result<HealthConnectSnapshot> {
        val client = getClientOrNull()
            ?: return Result.failure(IllegalStateException("Health Connect unavailable"))

        return runCatching {
            val zone = ZoneId.systemDefault()
            val startOfDay: Instant = LocalDate.now(zone).atStartOfDay(zone).toInstant()
            val now: Instant = Instant.now()
            val range = TimeRangeFilter.between(startOfDay, now)

            val granted = client.permissionController.getGrantedPermissions()

            val stepsPerm = HealthPermission.getReadPermission(StepsRecord::class)
            val activeCalPerm = HealthPermission.getReadPermission(ActiveCaloriesBurnedRecord::class)
            val totalCalPerm = HealthPermission.getReadPermission(TotalCaloriesBurnedRecord::class)
            val hrPerm = HealthPermission.getReadPermission(HeartRateRecord::class)

            val aggregateMetrics = buildSet {
                if (stepsPerm in granted) add(StepsRecord.COUNT_TOTAL)
                if (activeCalPerm in granted) add(ActiveCaloriesBurnedRecord.ACTIVE_CALORIES_TOTAL)
                if (totalCalPerm in granted) add(TotalCaloriesBurnedRecord.ENERGY_TOTAL)
                if (hrPerm in granted) add(HeartRateRecord.BPM_AVG)
            }

            var steps = 0L
            var activeKcal = 0
            var totalKcal = 0
            var avgHr: Long? = null

            if (aggregateMetrics.isNotEmpty()) {
                val agg = client.aggregate(
                    AggregateRequest(
                        metrics = aggregateMetrics,
                        timeRangeFilter = range
                    )
                )
                if (stepsPerm in granted) {
                    steps = agg[StepsRecord.COUNT_TOTAL] ?: 0L
                }
                if (activeCalPerm in granted) {
                    activeKcal = (agg[ActiveCaloriesBurnedRecord.ACTIVE_CALORIES_TOTAL]?.inKilocalories ?: 0.0).roundToInt()
                }
                if (totalCalPerm in granted) {
                    totalKcal = (agg[TotalCaloriesBurnedRecord.ENERGY_TOTAL]?.inKilocalories ?: 0.0).roundToInt()
                }
                if (hrPerm in granted) {
                    avgHr = agg[HeartRateRecord.BPM_AVG]
                }
            }

            var latestHr: Long? = null
            if (hrPerm in granted) {
                val hrRecords = client.readRecords(
                    ReadRecordsRequest(
                        recordType = HeartRateRecord::class,
                        timeRangeFilter = range
                    )
                )
                latestHr = hrRecords.records
                    .flatMap { it.samples }
                    .maxByOrNull { it.time }
                    ?.beatsPerMinute
            }

            HealthConnectSnapshot(
                steps = steps,
                activeCaloriesKcal = activeKcal,
                totalCaloriesKcal = totalKcal,
                avgHeartRateBpm = avgHr,
                latestHeartRateBpm = latestHr ?: avgHr
            )
        }
    }
}
