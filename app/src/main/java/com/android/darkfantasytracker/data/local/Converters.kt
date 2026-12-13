package com.android.darkfantasytracker.data.local

import androidx.room.TypeConverter
import com.android.darkfantasytracker.domain.model.ContractStatus
import com.android.darkfantasytracker.domain.model.ContractTier
import com.android.darkfantasytracker.domain.model.QuestDifficulty
import com.android.darkfantasytracker.domain.model.QuestType

class Converters {
    @TypeConverter
    fun fromQuestType(value: QuestType): String = value.name

    @TypeConverter
    fun toQuestType(value: String): QuestType = runCatching { QuestType.valueOf(value) }.getOrDefault(QuestType.DAILY_RITUAL)

    @TypeConverter
    fun fromQuestDifficulty(value: QuestDifficulty): String = value.name

    @TypeConverter
    fun toQuestDifficulty(value: String): QuestDifficulty = runCatching { QuestDifficulty.valueOf(value) }.getOrDefault(QuestDifficulty.EASY)

    @TypeConverter
    fun fromContractTier(value: ContractTier): String = value.name

    @TypeConverter
    fun toContractTier(value: String): ContractTier = runCatching { ContractTier.valueOf(value) }.getOrDefault(ContractTier.SCOUT)

    @TypeConverter
    fun fromContractStatus(value: ContractStatus): String = value.name

    @TypeConverter
    fun toContractStatus(value: String): ContractStatus = runCatching { ContractStatus.valueOf(value) }.getOrDefault(ContractStatus.ACTIVE)
}
