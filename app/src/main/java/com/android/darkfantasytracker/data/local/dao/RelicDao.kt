package com.android.darkfantasytracker.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.android.darkfantasytracker.data.local.entity.RelicEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RelicDao {
    @Query("SELECT * FROM relics")
    fun getRelics(): Flow<List<RelicEntity>>

    @Query("SELECT * FROM relics")
    suspend fun getRelicsOnce(): List<RelicEntity>

    @Query("SELECT * FROM relics WHERE id = :id LIMIT 1")
    suspend fun getRelicById(id: String): RelicEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRelic(relic: RelicEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRelics(relics: List<RelicEntity>)

    @Update
    suspend fun updateRelic(relic: RelicEntity)
}
