package com.android.darkfantasytracker.domain.repository

import com.android.darkfantasytracker.domain.model.Relic
import kotlinx.coroutines.flow.Flow

interface RelicRepository {
    fun getRelics(): Flow<List<Relic>>
    suspend fun getRelicsOnce(): List<Relic>
    suspend fun getRelicById(id: String): Relic?
    suspend fun updateRelic(relic: Relic)
}
