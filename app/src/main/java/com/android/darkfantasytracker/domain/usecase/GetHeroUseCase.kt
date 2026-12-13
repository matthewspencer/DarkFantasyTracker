package com.android.darkfantasytracker.domain.usecase

import com.android.darkfantasytracker.domain.model.Hero
import com.android.darkfantasytracker.domain.repository.HeroRepository
import kotlinx.coroutines.flow.Flow

class GetHeroUseCase(
    private val heroRepository: HeroRepository
) {
    operator fun invoke(): Flow<Hero?> = heroRepository.getHero()
}
