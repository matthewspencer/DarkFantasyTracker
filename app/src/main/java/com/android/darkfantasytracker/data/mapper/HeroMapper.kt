package com.android.darkfantasytracker.data.mapper

import com.android.darkfantasytracker.data.local.entity.HeroEntity
import com.android.darkfantasytracker.domain.model.Hero

fun HeroEntity.toDomain(): Hero = Hero(
    id = id,
    name = name,
    characterClass = characterClass,
    level = level,
    currentXp = currentXp,
    maxXp = maxXp,
    currentHp = currentHp,
    maxHp = maxHp,
    sanity = sanity,
    gold = gold,
    shards = shards,
    isPsychosis = isPsychosis
)

fun Hero.toEntity(): HeroEntity = HeroEntity(
    id = id,
    name = name,
    characterClass = characterClass,
    level = level,
    currentXp = currentXp,
    maxXp = maxXp,
    currentHp = currentHp,
    maxHp = maxHp,
    sanity = sanity,
    gold = gold,
    shards = shards,
    isPsychosis = isPsychosis
)
