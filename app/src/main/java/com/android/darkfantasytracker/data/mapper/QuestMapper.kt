package com.android.darkfantasytracker.data.mapper

import com.android.darkfantasytracker.data.local.entity.QuestEntity
import com.android.darkfantasytracker.domain.model.Quest

fun QuestEntity.toDomain(): Quest = Quest(
    id = id,
    title = title,
    description = description,
    type = type,
    difficulty = difficulty,
    isCompleted = isCompleted,
    createdAt = createdAt
)

fun Quest.toEntity(): QuestEntity = QuestEntity(
    id = id,
    title = title,
    description = description,
    type = type,
    difficulty = difficulty,
    isCompleted = isCompleted,
    createdAt = createdAt
)
