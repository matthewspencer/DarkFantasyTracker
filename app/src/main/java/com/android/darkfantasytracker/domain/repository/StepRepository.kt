package com.android.darkfantasytracker.domain.repository

import kotlinx.coroutines.flow.Flow

interface StepRepository {
    fun getStepsTodayFlow(): Flow<Int>
    suspend fun syncStepsToday(): Int
    suspend fun isPermissionGranted(): Boolean
}
