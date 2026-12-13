package com.android.darkfantasytracker.domain.repository

import com.android.darkfantasytracker.domain.model.DailyBattleState
import kotlinx.coroutines.flow.Flow

interface DailyBattleStateRepository {
    fun getState(epochDay: Long): Flow<DailyBattleState?>
    suspend fun getStateOnce(epochDay: Long): DailyBattleState?
    suspend fun insertState(state: DailyBattleState)
    suspend fun updateState(state: DailyBattleState)
}
