package com.android.darkfantasytracker.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "relics")
data class RelicEntity(
    @PrimaryKey val id: String,
    val isPurchased: Boolean,
    val purchaseCount: Int = 0
)
