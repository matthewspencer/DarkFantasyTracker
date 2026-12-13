package com.android.darkfantasytracker.data.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.android.darkfantasytracker.domain.repository.StepRepository
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class StepSyncWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams), KoinComponent {

    private val stepRepository: StepRepository by inject()

    override suspend fun doWork(): Result {
        return try {
            stepRepository.syncStepsToday()
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}
