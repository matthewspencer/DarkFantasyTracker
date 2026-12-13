package com.android.darkfantasytracker.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.android.darkfantasytracker.domain.model.QuestDifficulty
import com.android.darkfantasytracker.domain.model.QuestType

@Entity(tableName = "quests")
data class QuestEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val type: QuestType,
    val difficulty: QuestDifficulty,
    val isCompleted: Boolean,
    val createdAt: Long
)
