package com.android.darkfantasytracker.data.repository

import com.android.darkfantasytracker.data.local.dao.QuestDao
import com.android.darkfantasytracker.data.mapper.toDomain
import com.android.darkfantasytracker.data.mapper.toEntity
import com.android.darkfantasytracker.domain.model.Quest
import com.android.darkfantasytracker.domain.repository.QuestRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class QuestRepositoryImpl(
    private val questDao: QuestDao
) : QuestRepository {

    override fun getQuests(): Flow<List<Quest>> {
        return questDao.getQuests().map { list -> list.map { it.toDomain() } }
    }

    override suspend fun getQuestById(id: Long): Quest? {
        return questDao.getQuestById(id)?.toDomain()
    }

    override suspend fun insertQuest(quest: Quest) {
        questDao.insertQuest(quest.toEntity())
    }

    override suspend fun updateQuest(quest: Quest) {
        questDao.updateQuest(quest.toEntity())
    }

    override suspend fun deleteQuest(quest: Quest) {
        questDao.deleteQuest(quest.toEntity())
    }
}
