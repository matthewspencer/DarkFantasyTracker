package com.android.darkfantasytracker.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.android.darkfantasytracker.data.local.entity.MonsterContractEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MonsterContractDao {
    @Query("SELECT * FROM monster_contracts WHERE id = 1 LIMIT 1")
    fun getContract(): Flow<MonsterContractEntity?>

    @Query("SELECT * FROM monster_contracts WHERE id = 1 LIMIT 1")
    suspend fun getContractOnce(): MonsterContractEntity?

    @Query("SELECT * FROM monster_contracts WHERE status != 'ACTIVE' ORDER BY startDateEpochDay DESC")
    fun getCompletedContracts(): Flow<List<MonsterContractEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContract(contract: MonsterContractEntity)

    @Update
    suspend fun updateContract(contract: MonsterContractEntity)

    @Query("DELETE FROM monster_contracts")
    suspend fun deleteContract()
}
