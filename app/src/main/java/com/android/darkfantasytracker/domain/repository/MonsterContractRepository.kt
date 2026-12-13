package com.android.darkfantasytracker.domain.repository

import com.android.darkfantasytracker.domain.model.MonsterContract
import kotlinx.coroutines.flow.Flow

interface MonsterContractRepository {
    fun getContract(): Flow<MonsterContract?>
    suspend fun getContractOnce(): MonsterContract?
    fun getCompletedContracts(): Flow<List<MonsterContract>>
    suspend fun insertContract(contract: MonsterContract)
    suspend fun updateContract(contract: MonsterContract)
    suspend fun deleteContract()
}
