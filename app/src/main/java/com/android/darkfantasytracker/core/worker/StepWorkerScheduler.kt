package com.android.darkfantasytracker.core.worker

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.android.darkfantasytracker.data.worker.StepSyncWorker
import java.util.concurrent.TimeUnit

object StepWorkerScheduler {
    private const val WORK_NAME = "dark_fantasy_step_sync_work"

    fun schedulePeriodicSync(context: Context) {
        val workRequest = PeriodicWorkRequestBuilder<StepSyncWorker>(
            repeatInterval = 15,
            repeatIntervalTimeUnit = TimeUnit.MINUTES
        ).build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            workRequest
        )
    }
}
