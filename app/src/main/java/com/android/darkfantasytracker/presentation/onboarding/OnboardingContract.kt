package com.android.darkfantasytracker.presentation.onboarding

import com.android.darkfantasytracker.domain.model.ContractTier

data class OnboardingUiState(
    val currentStep: Int = 0,
    val selectedTier: ContractTier = ContractTier.SCOUT,
    val isFirstLaunchCompleted: Boolean = false,
    val isCompleted: Boolean = false
)

sealed interface OnboardingUiEvent {
    data object NextStep : OnboardingUiEvent
    data object PreviousStep : OnboardingUiEvent
    data class SelectTier(val tier: ContractTier) : OnboardingUiEvent
    data object CompleteOnboarding : OnboardingUiEvent
}
