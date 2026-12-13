package com.android.darkfantasytracker.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.android.darkfantasytracker.data.local.entity.HeroEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HeroDao {
    @Query("SELECT * FROM heroes WHERE id = 1 LIMIT 1")
    fun getHero(): Flow<HeroEntity?>

    @Query("SELECT * FROM heroes WHERE id = 1 LIMIT 1")
    suspend fun getHeroOnce(): HeroEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHero(hero: HeroEntity)

    @Update
    suspend fun updateHero(hero: HeroEntity)
}
