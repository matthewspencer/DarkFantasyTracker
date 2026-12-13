package com.android.darkfantasytracker.data.repository

import com.android.darkfantasytracker.data.local.dao.HeroDao
import com.android.darkfantasytracker.data.mapper.toDomain
import com.android.darkfantasytracker.data.mapper.toEntity
import com.android.darkfantasytracker.domain.model.Hero
import com.android.darkfantasytracker.domain.repository.HeroRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class HeroRepositoryImpl(
    private val heroDao: HeroDao
) : HeroRepository {

    override fun getHero(): Flow<Hero?> {
        return heroDao.getHero().map { it?.toDomain() }
    }

    override suspend fun updateHero(hero: Hero) {
        heroDao.updateHero(hero.toEntity())
    }

    override suspend fun insertHero(hero: Hero) {
        heroDao.insertHero(hero.toEntity())
    }
}
