package com.android.darkfantasytracker.domain.model

data class Quest(
    val id: Long = 0,
    val title: String,
    val description: String,
    val type: QuestType,
    val difficulty: QuestDifficulty,
    val isCompleted: Boolean,
    val createdAt: Long = System.currentTimeMillis()
)
