package com.android.darkfantasytracker.data.mapper

import com.android.darkfantasytracker.data.local.entity.MonsterContractEntity
import com.android.darkfantasytracker.domain.model.MonsterContract

fun MonsterContractEntity.toDomain(): MonsterContract = MonsterContract(
    id = id,
    name = name,
    tier = tier,
    maxHp = maxHp,
    currentHp = currentHp,
    baseArmorPercent = baseArmorPercent,
    startDateEpochDay = startDateEpochDay,
    durationDays = durationDays,
    status = status,
    goldReward = goldReward
)

fun MonsterContract.toEntity(): MonsterContractEntity = MonsterContractEntity(
    id = id,
    name = name,
    tier = tier,
    maxHp = maxHp,
    currentHp = currentHp,
    baseArmorPercent = baseArmorPercent,
    startDateEpochDay = startDateEpochDay,
    durationDays = durationDays,
    status = status,
    goldReward = goldReward
)
