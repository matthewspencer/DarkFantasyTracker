package com.android.darkfantasytracker.data.repository

import com.android.darkfantasytracker.data.local.dao.DailyBattleStateDao
import com.android.darkfantasytracker.data.mapper.toDomain
import com.android.darkfantasytracker.data.mapper.toEntity
import com.android.darkfantasytracker.domain.model.DailyBattleState
import com.android.darkfantasytracker.domain.repository.DailyBattleStateRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class DailyBattleStateRepositoryImpl(
    private val stateDao: DailyBattleStateDao
) : DailyBattleStateRepository {

    override fun getState(epochDay: Long): Flow<DailyBattleState?> {
        return stateDao.getState(epochDay).map { it?.toDomain() }
    }

    override suspend fun getStateOnce(epochDay: Long): DailyBattleState? {
        return stateDao.getStateOnce(epochDay)?.toDomain()
    }

    override suspend fun insertState(state: DailyBattleState) {
        stateDao.insertState(state.toEntity())
    }

    override suspend fun updateState(state: DailyBattleState) {
        stateDao.updateState(state.toEntity())
    }
}
