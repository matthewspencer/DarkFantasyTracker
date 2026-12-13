package com.android.darkfantasytracker.presentation.home

import com.android.darkfantasytracker.domain.model.ContractTier
import com.android.darkfantasytracker.domain.model.DailyBattleState
import com.android.darkfantasytracker.domain.model.Hero
import com.android.darkfantasytracker.domain.model.MonsterContract
import com.android.darkfantasytracker.domain.model.Quest
import com.android.darkfantasytracker.domain.model.QuestDifficulty
import com.android.darkfantasytracker.domain.model.QuestType

data class HomeUiState(
    val hero: Hero? = null,
    val contract: MonsterContract? = null,
    val dailyState: DailyBattleState? = null,
    val stepsToday: Int = 0,
    val isStepPermissionGranted: Boolean = true,
    val selectedTab: QuestType = QuestType.DAILY_RITUAL,
    val quests: List<Quest> = emptyList(),
    val isAddDialogVisible: Boolean = false,
    val isResetDialogVisible: Boolean = false,
    val chronicleLog: String = "Тьма сгущается над вашей обителью... Выберите обряд или вступите в бой."
) {
    val filteredQuests: List<Quest>
        get() = quests.filter { it.type == selectedTab }
}

sealed interface HomeUiEvent {
    data class SelectTab(val tab: QuestType) : HomeUiEvent
    data class ToggleQuest(val questId: Long, val isCompleted: Boolean) : HomeUiEvent
    data class AddQuest(
        val title: String,
        val description: String,
        val type: QuestType,
        val difficulty: QuestDifficulty
    ) : HomeUiEvent
    data class DeleteQuest(val questId: Long) : HomeUiEvent
    data class SelectContract(val tier: ContractTier) : HomeUiEvent
    data object SyncSteps : HomeUiEvent
    data object CheckPermissions : HomeUiEvent
    data object ShowAddDialog : HomeUiEvent
    data object DismissAddDialog : HomeUiEvent
    data object ShowResetDialog : HomeUiEvent
    data object DismissResetDialog : HomeUiEvent
    data object ConfirmResetProgress : HomeUiEvent
}
