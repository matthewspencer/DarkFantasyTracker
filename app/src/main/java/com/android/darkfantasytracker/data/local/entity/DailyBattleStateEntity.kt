package com.android.darkfantasytracker.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_battle_states")
data class DailyBattleStateEntity(
    @PrimaryKey val epochDay: Long,
    val stepsCount: Int,
    val directStepDamageDealt: Int,
    val tasksCompletedCount: Int,
    val isNightPenaltyProcessed: Boolean
)
