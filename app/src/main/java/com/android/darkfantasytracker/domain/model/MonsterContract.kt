package com.android.darkfantasytracker.domain.model

data class MonsterContract(
    val id: Long = 1,
    val name: String,
    val tier: ContractTier,
    val maxHp: Int,
    val currentHp: Int,
    val baseArmorPercent: Int = 80,
    val startDateEpochDay: Long,
    val durationDays: Int,
    val status: ContractStatus,
    val goldReward: Int
)
