package com.android.darkfantasytracker.domain.usecase

import com.android.darkfantasytracker.domain.model.Relic
import com.android.darkfantasytracker.domain.repository.RelicRepository
import kotlinx.coroutines.flow.Flow

class GetRelicsUseCase(
    private val relicRepository: RelicRepository
) {
    operator fun invoke(): Flow<List<Relic>> = relicRepository.getRelics()
}
