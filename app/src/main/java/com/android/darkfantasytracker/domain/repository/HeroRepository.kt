package com.android.darkfantasytracker.domain.repository

import com.android.darkfantasytracker.domain.model.Hero
import kotlinx.coroutines.flow.Flow

interface HeroRepository {
    fun getHero(): Flow<Hero?>
    suspend fun updateHero(hero: Hero)
    suspend fun insertHero(hero: Hero)
}
