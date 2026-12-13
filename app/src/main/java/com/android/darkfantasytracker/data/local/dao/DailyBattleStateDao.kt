package com.android.darkfantasytracker.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.android.darkfantasytracker.data.local.entity.DailyBattleStateEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DailyBattleStateDao {
    @Query("SELECT * FROM daily_battle_states WHERE epochDay = :epochDay LIMIT 1")
    fun getState(epochDay: Long): Flow<DailyBattleStateEntity?>

    @Query("SELECT * FROM daily_battle_states WHERE epochDay = :epochDay LIMIT 1")
    suspend fun getStateOnce(epochDay: Long): DailyBattleStateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertState(state: DailyBattleStateEntity)

    @Update
    suspend fun updateState(state: DailyBattleStateEntity)
}
