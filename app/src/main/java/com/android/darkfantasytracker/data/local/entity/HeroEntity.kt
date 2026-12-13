package com.android.darkfantasytracker.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "heroes")
data class HeroEntity(
    @PrimaryKey val id: Long = 1,
    val name: String,
    val characterClass: String,
    val level: Int,
    val currentXp: Int,
    val maxXp: Int,
    val currentHp: Int,
    val maxHp: Int,
    val sanity: Int,
    val gold: Int,
    val shards: Int,
    val isPsychosis: Boolean
)
