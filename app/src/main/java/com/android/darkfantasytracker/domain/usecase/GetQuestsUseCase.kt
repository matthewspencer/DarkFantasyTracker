package com.android.darkfantasytracker.domain.usecase

import com.android.darkfantasytracker.domain.model.Quest
import com.android.darkfantasytracker.domain.repository.QuestRepository
import kotlinx.coroutines.flow.Flow

class GetQuestsUseCase(
    private val questRepository: QuestRepository
) {
    operator fun invoke(): Flow<List<Quest>> = questRepository.getQuests()
}
