package com.android.darkfantasytracker.presentation.bestiary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.android.darkfantasytracker.domain.model.MonsterContract
import com.android.darkfantasytracker.domain.repository.MonsterContractRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class BestiaryViewModel(
    contractRepository: MonsterContractRepository
) : ViewModel() {

    val completedContracts: StateFlow<List<MonsterContract>> = contractRepository.getCompletedContracts()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
}
