package com.android.darkfantasytracker.data.mapper

import com.android.darkfantasytracker.data.local.entity.DailyBattleStateEntity
import com.android.darkfantasytracker.domain.model.DailyBattleState

fun DailyBattleStateEntity.toDomain(): DailyBattleState = DailyBattleState(
    epochDay = epochDay,
    stepsCount = stepsCount,
    directStepDamageDealt = directStepDamageDealt,
    tasksCompletedCount = tasksCompletedCount,
    isNightPenaltyProcessed = isNightPenaltyProcessed
)

fun DailyBattleState.toEntity(): DailyBattleStateEntity = DailyBattleStateEntity(
    epochDay = epochDay,
    stepsCount = stepsCount,
    directStepDamageDealt = directStepDamageDealt,
    tasksCompletedCount = tasksCompletedCount,
    isNightPenaltyProcessed = isNightPenaltyProcessed
)
