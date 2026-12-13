package com.android.darkfantasytracker.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.android.darkfantasytracker.domain.model.ContractStatus
import com.android.darkfantasytracker.domain.model.ContractTier

@Entity(tableName = "monster_contracts")
data class MonsterContractEntity(
    @PrimaryKey val id: Long = 1,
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
