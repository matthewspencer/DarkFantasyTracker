package com.android.darkfantasytracker.presentation.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.android.darkfantasytracker.domain.repository.OnboardingRepository
import com.android.darkfantasytracker.domain.usecase.SelectContractUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class OnboardingViewModel(
    private val onboardingRepository: OnboardingRepository,
    private val selectContractUseCase: SelectContractUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        OnboardingUiState(
            isFirstLaunchCompleted = onboardingRepository.isFirstLaunchCompleted()
        )
    )
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    fun onEvent(event: OnboardingUiEvent) {
        when (event) {
            OnboardingUiEvent.NextStep -> {
                _uiState.update { currentState ->
                    if (currentState.currentStep < 3) {
                        currentState.copy(currentStep = currentState.currentStep + 1)
                    } else {
                        currentState
                    }
                }
            }

            OnboardingUiEvent.PreviousStep -> {
                _uiState.update { currentState ->
                    if (currentState.currentStep > 0) {
                        currentState.copy(currentStep = currentState.currentStep - 1)
                    } else {
                        currentState
                    }
                }
            }

            is OnboardingUiEvent.SelectTier -> {
                _uiState.update { it.copy(selectedTier = event.tier) }
            }

            OnboardingUiEvent.CompleteOnboarding -> {
                viewModelScope.launch {
                    selectContractUseCase(_uiState.value.selectedTier)
                    onboardingRepository.setFirstLaunchCompleted(true)
                    _uiState.update { it.copy(isCompleted = true, isFirstLaunchCompleted = true) }
                }
            }
        }
    }
}
