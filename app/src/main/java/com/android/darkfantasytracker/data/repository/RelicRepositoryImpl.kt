package com.android.darkfantasytracker.data.repository

import com.android.darkfantasytracker.data.local.dao.RelicDao
import com.android.darkfantasytracker.data.mapper.toDomain
import com.android.darkfantasytracker.data.mapper.toEntity
import com.android.darkfantasytracker.domain.model.Relic
import com.android.darkfantasytracker.domain.repository.RelicRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RelicRepositoryImpl(
    private val relicDao: RelicDao
) : RelicRepository {
    override fun getRelics(): Flow<List<Relic>> {
        return relicDao.getRelics().map { list -> list.map { it.toDomain() } }
    }

    override suspend fun getRelicsOnce(): List<Relic> {
        return relicDao.getRelicsOnce().map { it.toDomain() }
    }

    override suspend fun getRelicById(id: String): Relic? {
        return relicDao.getRelicById(id)?.toDomain()
    }

    override suspend fun updateRelic(relic: Relic) {
        relicDao.updateRelic(relic.toEntity())
    }
}
