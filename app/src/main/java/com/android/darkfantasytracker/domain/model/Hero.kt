package com.android.darkfantasytracker.domain.model

data class Hero(
    val id: Long = 1,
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
    val isPsychosis: Boolean = false
)
