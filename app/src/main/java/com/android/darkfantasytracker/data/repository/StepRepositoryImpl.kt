package com.android.darkfantasytracker.data.repository

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.request.AggregateRequest
import androidx.health.connect.client.time.TimeRangeFilter
import com.android.darkfantasytracker.domain.engine.BattleEngine
import com.android.darkfantasytracker.domain.repository.StepRepository
import com.android.darkfantasytracker.domain.usecase.ProcessStepUpdateUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class StepRepositoryImpl(
    private val context: Context,
    private val processStepUpdateUseCase: ProcessStepUpdateUseCase
) : StepRepository, SensorEventListener {

    private val prefs = context.getSharedPreferences("dark_fantasy_steps_prefs", Context.MODE_PRIVATE)
    private val _stepsFlow = MutableStateFlow(0)

    private val healthConnectClient by lazy {
        if (HealthConnectClient.getSdkStatus(context) == HealthConnectClient.SDK_AVAILABLE) {
            HealthConnectClient.getOrCreate(context)
        } else {
            null
        }
    }

    override fun getStepsTodayFlow(): Flow<Int> = _stepsFlow.asStateFlow()

    override suspend fun isPermissionGranted(): Boolean = withContext(Dispatchers.IO) {
        val hasHealthConnPermission = checkHealthConnectPermission()
        val hasActivityPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACTIVITY_RECOGNITION
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
        hasHealthConnPermission || hasActivityPermission
    }

    override suspend fun syncStepsToday(): Int = withContext(Dispatchers.IO) {
        var steps = 0

        if (checkHealthConnectPermission()) {
            steps = fetchHealthConnectSteps()
        }

        if (steps <= 0) {
            steps = fetchSensorStepsFallback()
        }

        _stepsFlow.value = steps
        processStepUpdateUseCase(steps)
        steps
    }

    private suspend fun checkHealthConnectPermission(): Boolean {
        return try {
            val client = healthConnectClient ?: return false
            val granted = client.permissionController.getGrantedPermissions()
            granted.contains(HealthPermission.getReadPermission(StepsRecord::class))
        } catch (e: Exception) {
            false
        }
    }

    private suspend fun fetchHealthConnectSteps(): Int {
        return try {
            val client = healthConnectClient ?: return 0
            val startOfDay = LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant()
            val now = Instant.now()
            val response = client.aggregate(
                AggregateRequest(
                    metrics = setOf(StepsRecord.COUNT_TOTAL),
                    timeRangeFilter = TimeRangeFilter.between(startOfDay, now)
                )
            )
            (response[StepsRecord.COUNT_TOTAL] ?: 0L).toInt()
        } catch (e: Exception) {
            0
        }
    }

    private fun fetchSensorStepsFallback(): Int {
        val todayEpoch = BattleEngine.getCurrentEpochDay()
        val savedEpoch = prefs.getLong("baseline_epoch", -1)
        val baselineSteps = prefs.getInt("baseline_steps", 0)
        val lastSensorValue = prefs.getInt("last_sensor_value", 0)

        val currentSensorValue = prefs.getInt("current_sensor_value", lastSensorValue)
        if (savedEpoch == todayEpoch && currentSensorValue >= baselineSteps) {
            return (currentSensorValue - baselineSteps).coerceAtLeast(0)
        }
        return prefs.getInt("today_steps_cache", 0)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type == Sensor.TYPE_STEP_COUNTER) {
            val rawSensorValue = event.values[0].toInt()
            val todayEpoch = BattleEngine.getCurrentEpochDay()
            val savedEpoch = prefs.getLong("baseline_epoch", -1)
            var baselineSteps = prefs.getInt("baseline_steps", -1)
            val lastSensorValue = prefs.getInt("last_sensor_value", 0)

            if (savedEpoch != todayEpoch || baselineSteps < 0 || rawSensorValue < lastSensorValue) {
                baselineSteps = rawSensorValue
                prefs.edit()
                    .putLong("baseline_epoch", todayEpoch)
                    .putInt("baseline_steps", baselineSteps)
                    .apply()
            }

            val stepsToday = (rawSensorValue - baselineSteps).coerceAtLeast(0)
            prefs.edit()
                .putInt("last_sensor_value", rawSensorValue)
                .putInt("current_sensor_value", rawSensorValue)
                .putInt("today_steps_cache", stepsToday)
                .apply()

            _stepsFlow.value = stepsToday
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}
