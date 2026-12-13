package com.android.darkfantasytracker.data.repository

import com.android.darkfantasytracker.data.local.dao.MonsterContractDao
import com.android.darkfantasytracker.data.mapper.toDomain
import com.android.darkfantasytracker.data.mapper.toEntity
import com.android.darkfantasytracker.domain.model.MonsterContract
import com.android.darkfantasytracker.domain.repository.MonsterContractRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class MonsterContractRepositoryImpl(
    private val contractDao: MonsterContractDao
) : MonsterContractRepository {

    override fun getContract(): Flow<MonsterContract?> {
        return contractDao.getContract().map { it?.toDomain() }
    }

    override suspend fun getContractOnce(): MonsterContract? {
        return contractDao.getContractOnce()?.toDomain()
    }

    override fun getCompletedContracts(): Flow<List<MonsterContract>> {
        return contractDao.getCompletedContracts().map { list -> list.map { it.toDomain() } }
    }

    override suspend fun insertContract(contract: MonsterContract) {
        contractDao.insertContract(contract.toEntity())
    }

    override suspend fun updateContract(contract: MonsterContract) {
        contractDao.updateContract(contract.toEntity())
    }

    override suspend fun deleteContract() {
        contractDao.deleteContract()
    }
}
