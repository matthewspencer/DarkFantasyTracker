package com.android.darkfantasytracker.presentation.exile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.android.darkfantasytracker.domain.model.Hero
import com.android.darkfantasytracker.domain.model.Quest
import com.android.darkfantasytracker.domain.model.Relic
import com.android.darkfantasytracker.domain.usecase.GetHeroUseCase
import com.android.darkfantasytracker.domain.usecase.GetQuestsUseCase
import com.android.darkfantasytracker.domain.usecase.GetRelicsUseCase
import com.android.darkfantasytracker.domain.usecase.ResetProgressUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ExileUiState(
    val hero: Hero? = null,
    val relics: List<Relic> = emptyList(),
    val quests: List<Quest> = emptyList(),
    val isResetDialogVisible: Boolean = false
) {
    val completedQuestsCount: Int
        get() = quests.count { it.isCompleted }
}

class ExileViewModel(
    getHeroUseCase: GetHeroUseCase,
    getRelicsUseCase: GetRelicsUseCase,
    getQuestsUseCase: GetQuestsUseCase,
    private val resetProgressUseCase: ResetProgressUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExileUiState())
    val uiState: StateFlow<ExileUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(getHeroUseCase(), getRelicsUseCase(), getQuestsUseCase()) { hero, relics, quests ->
                Triple(hero, relics, quests)
            }.collect { (hero, relics, quests) ->
                _uiState.update { it.copy(hero = hero, relics = relics, quests = quests) }
            }
        }
    }

    fun showResetDialog() {
        _uiState.update { it.copy(isResetDialogVisible = true) }
    }

    fun dismissResetDialog() {
        _uiState.update { it.copy(isResetDialogVisible = false) }
    }

    fun confirmReset(onResetFinished: () -> Unit) {
        viewModelScope.launch {
            resetProgressUseCase()
            _uiState.update { it.copy(isResetDialogVisible = false) }
            onResetFinished()
        }
    }
}
