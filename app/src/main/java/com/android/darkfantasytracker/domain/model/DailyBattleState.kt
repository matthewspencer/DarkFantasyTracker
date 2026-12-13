package com.android.darkfantasytracker.domain.model

data class DailyBattleState(
    val epochDay: Long,
    val stepsCount: Int = 0,
    val directStepDamageDealt: Int = 0,
    val tasksCompletedCount: Int = 0,
    val isNightPenaltyProcessed: Boolean = false
)
