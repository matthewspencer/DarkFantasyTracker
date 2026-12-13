package com.android.darkfantasytracker.domain.usecase

import com.android.darkfantasytracker.domain.repository.StepRepository

class CheckStepPermissionUseCase(
    private val stepRepository: StepRepository
) {
    suspend operator fun invoke(): Boolean {
        return stepRepository.isPermissionGranted()
    }
}
