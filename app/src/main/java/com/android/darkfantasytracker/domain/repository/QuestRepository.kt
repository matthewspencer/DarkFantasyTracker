package com.android.darkfantasytracker.domain.repository

import com.android.darkfantasytracker.domain.model.Quest
import kotlinx.coroutines.flow.Flow

interface QuestRepository {
    fun getQuests(): Flow<List<Quest>>
    suspend fun getQuestById(id: Long): Quest?
    suspend fun insertQuest(quest: Quest)
    suspend fun updateQuest(quest: Quest)
    suspend fun deleteQuest(quest: Quest)
}
