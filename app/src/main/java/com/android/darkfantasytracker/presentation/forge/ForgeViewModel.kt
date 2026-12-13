package com.android.darkfantasytracker.presentation.forge

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.android.darkfantasytracker.domain.model.Hero
import com.android.darkfantasytracker.domain.model.Relic
import com.android.darkfantasytracker.domain.usecase.BuyRelicUseCase
import com.android.darkfantasytracker.domain.usecase.GetHeroUseCase
import com.android.darkfantasytracker.domain.usecase.GetRelicsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ForgeUiState(
    val hero: Hero? = null,
    val relics: List<Relic> = emptyList(),
    val message: String? = null
)

class ForgeViewModel(
    getHeroUseCase: GetHeroUseCase,
    getRelicsUseCase: GetRelicsUseCase,
    private val buyRelicUseCase: BuyRelicUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ForgeUiState())
    val uiState: StateFlow<ForgeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(getHeroUseCase(), getRelicsUseCase()) { hero, relics ->
                Pair(hero, relics)
            }.collect { (hero, relics) ->
                _uiState.update { it.copy(hero = hero, relics = relics) }
            }
        }
    }

    fun buyRelic(relicId: String) {
        viewModelScope.launch {
            val success = buyRelicUseCase(relicId)
            val msg = if (success) {
                when (relicId) {
                    "ELIXIR" -> "Эликсир выпит. Рассудок очищен!"
                    "WHETSTONE" -> "Точильный камень выкован. Урон обрядов увеличен!"
                    "BOOTS" -> "Сапоги Скитальца созданы. Броня врага тает быстрее!"
                    "BLADE_ABYSS" -> "Клинок Бездны дарован Бездной. Чистый урон шагов вырос!"
                    else -> "Артефакт получен."
                }
            } else {
                "Недостаточно золота или осколков!"
            }
            _uiState.update { it.copy(message = msg) }
        }
    }

    fun clearMessage() {
        _uiState.update { it.copy(message = null) }
    }
}
