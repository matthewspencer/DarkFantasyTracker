package com.android.darkfantasytracker.domain.usecase

import com.android.darkfantasytracker.domain.repository.StepRepository

class SyncStepsUseCase(
    private val stepRepository: StepRepository
) {
    suspend operator fun invoke(): Int {
        return stepRepository.syncStepsToday()
    }
}
