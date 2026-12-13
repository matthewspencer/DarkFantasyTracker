package com.android.darkfantasytracker.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.android.darkfantasytracker.domain.engine.BattleEngine
import com.android.darkfantasytracker.domain.model.Quest
import com.android.darkfantasytracker.domain.model.QuestType
import com.android.darkfantasytracker.domain.repository.DailyBattleStateRepository
import com.android.darkfantasytracker.domain.repository.MonsterContractRepository
import com.android.darkfantasytracker.domain.repository.QuestRepository
import com.android.darkfantasytracker.domain.repository.StepRepository
import com.android.darkfantasytracker.domain.usecase.CheckDailyTransitionUseCase
import com.android.darkfantasytracker.domain.usecase.CheckStepPermissionUseCase
import com.android.darkfantasytracker.domain.usecase.CompleteQuestUseCase
import com.android.darkfantasytracker.domain.usecase.GetHeroUseCase
import com.android.darkfantasytracker.domain.usecase.GetQuestsUseCase
import com.android.darkfantasytracker.domain.usecase.ResetProgressUseCase
import com.android.darkfantasytracker.domain.usecase.SelectContractUseCase
import com.android.darkfantasytracker.domain.usecase.SyncStepsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeViewModel(
    private val getHeroUseCase: GetHeroUseCase,
    private val getQuestsUseCase: GetQuestsUseCase,
    private val completeQuestUseCase: CompleteQuestUseCase,
    private val questRepository: QuestRepository,
    private val monsterContractRepository: MonsterContractRepository,
    private val dailyStateRepository: DailyBattleStateRepository,
    private val selectContractUseCase: SelectContractUseCase,
    private val checkDailyTransitionUseCase: CheckDailyTransitionUseCase,
    private val syncStepsUseCase: SyncStepsUseCase,
    private val checkStepPermissionUseCase: CheckStepPermissionUseCase,
    private val stepRepository: StepRepository,
    private val resetProgressUseCase: ResetProgressUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            checkDailyTransitionUseCase()
            checkPermissionsAndSync()

            val todayEpoch = BattleEngine.getCurrentEpochDay()
            combine(
                getHeroUseCase(),
                getQuestsUseCase(),
                monsterContractRepository.getContract(),
                dailyStateRepository.getState(todayEpoch)
            ) { hero, quests, contract, dailyState ->
                Tuple4(hero, quests, contract, dailyState)
            }.collect { (hero, quests, contract, dailyState) ->
                _uiState.update { currentState ->
                    val previousHero = currentState.hero
                    var newLog = currentState.chronicleLog

                    if (previousHero != null && hero != null) {
                        if (hero.level > previousHero.level) {
                            newLog = "ВНИМАНИЕ! Ваша сила возрастает среди мрака! Достигнут уровень ${hero.level}!"
                        } else if (!previousHero.isPsychosis && hero.isPsychosis) {
                            newLog = "РАССУДОК УГАС. Ваше сознание поглотил Психоз (-50% к опыту)!"
                        } else if (previousHero.isPsychosis && !hero.isPsychosis) {
                            newLog = "Рассудок восстанавливается. Морок психоза отступил."
                        }
                    }

                    currentState.copy(
                        hero = hero,
                        quests = quests,
                        contract = contract,
                        dailyState = dailyState,
                        stepsToday = dailyState?.stepsCount ?: currentState.stepsToday,
                        chronicleLog = newLog
                    )
                }
            }
        }

        viewModelScope.launch {
            stepRepository.getStepsTodayFlow().collect { steps ->
                _uiState.update { it.copy(stepsToday = steps) }
            }
        }
    }

    fun syncSteps() {
        viewModelScope.launch {
            checkPermissionsAndSync()
        }
    }

    private suspend fun checkPermissionsAndSync() {
        val granted = checkStepPermissionUseCase()
        _uiState.update { it.copy(isStepPermissionGranted = granted) }
        if (granted) {
            syncStepsUseCase()
        }
    }

    fun onEvent(event: HomeUiEvent) {
        when (event) {
            is HomeUiEvent.SelectTab -> {
                _uiState.update { it.copy(selectedTab = event.tab) }
            }

            is HomeUiEvent.ToggleQuest -> {
                viewModelScope.launch {
                    val quest = _uiState.value.quests.find { it.id == event.questId }
                    completeQuestUseCase(event.questId, event.isCompleted)

                    if (quest != null && event.isCompleted) {
                        val logMsg = when (quest.type) {
                            QuestType.DAILY_RITUAL -> "Обряд «${quest.title}» исполнен. Урон врагу нанесён!"
                            QuestType.BOUNTY -> "Контракт «${quest.title}» выполнен! Награда получена."
                            QuestType.CORRUPTION -> "Скверна «${quest.title}» восторжествовала... Душа несёт урон."
                        }
                        _uiState.update { it.copy(chronicleLog = logMsg) }
                    }
                }
            }

            is HomeUiEvent.AddQuest -> {
                viewModelScope.launch {
                    val newQuest = Quest(
                        title = event.title,
                        description = event.description,
                        type = event.type,
                        difficulty = event.difficulty,
                        isCompleted = false
                    )
                    questRepository.insertQuest(newQuest)
                    _uiState.update {
                        it.copy(
                            isAddDialogVisible = false,
                            chronicleLog = "Новый обряд «${event.title}» начертан в летописи судеб."
                        )
                    }
                }
            }

            is HomeUiEvent.DeleteQuest -> {
                viewModelScope.launch {
                    val quest = _uiState.value.quests.find { it.id == event.questId }
                    if (quest != null) {
                        questRepository.deleteQuest(quest)
                        _uiState.update {
                            it.copy(chronicleLog = "Обряд «${quest.title}» изгнан и предан забвению.")
                        }
                    }
                }
            }

            is HomeUiEvent.SelectContract -> {
                viewModelScope.launch {
                    selectContractUseCase(event.tier)
                    _uiState.update {
                        it.copy(chronicleLog = "Заключён контракт: ${event.tier.title}. Да начнётся охота!")
                    }
                }
            }

            HomeUiEvent.ShowResetDialog -> {
                _uiState.update { it.copy(isResetDialogVisible = true) }
            }

            HomeUiEvent.DismissResetDialog -> {
                _uiState.update { it.copy(isResetDialogVisible = false) }
            }

            HomeUiEvent.ConfirmResetProgress -> {
                viewModelScope.launch {
                    resetProgressUseCase()
                    _uiState.update { it.copy(isResetDialogVisible = false) }
                }
            }

            HomeUiEvent.SyncSteps -> {
                syncSteps()
            }

            HomeUiEvent.CheckPermissions -> {
                viewModelScope.launch {
                    checkPermissionsAndSync()
                }
            }

            HomeUiEvent.ShowAddDialog -> {
                _uiState.update { it.copy(isAddDialogVisible = true) }
            }

            HomeUiEvent.DismissAddDialog -> {
                _uiState.update { it.copy(isAddDialogVisible = false) }
            }
        }
    }
}

private data class Tuple4<A, B, C, D>(
    val a: A,
    val b: B,
    val c: C,
    val d: D
)
