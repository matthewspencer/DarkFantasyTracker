package com.android.darkfantasytracker.data.mapper

import com.android.darkfantasytracker.data.local.entity.RelicEntity
import com.android.darkfantasytracker.domain.model.Relic

fun RelicEntity.toDomain(): Relic = Relic(
    id = id,
    isPurchased = isPurchased,
    purchaseCount = purchaseCount
)

fun Relic.toEntity(): RelicEntity = RelicEntity(
    id = id,
    isPurchased = isPurchased,
    purchaseCount = purchaseCount
)
