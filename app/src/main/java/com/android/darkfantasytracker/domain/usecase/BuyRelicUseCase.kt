package com.android.darkfantasytracker.domain.usecase

import com.android.darkfantasytracker.domain.repository.HeroRepository
import com.android.darkfantasytracker.domain.repository.RelicRepository
import kotlinx.coroutines.flow.firstOrNull

class BuyRelicUseCase(
    private val heroRepository: HeroRepository,
    private val relicRepository: RelicRepository
) {
    suspend operator fun invoke(relicId: String): Boolean {
        val hero = heroRepository.getHero().firstOrNull() ?: return false
        val relic = relicRepository.getRelicById(relicId) ?: return false

        if (relic.isPurchased && relicId != "ELIXIR") return false

        val (goldCost, shardsCost) = when (relicId) {
            "ELIXIR" -> Pair(50, 0)
            "WHETSTONE" -> Pair(150, 0)
            "BOOTS" -> Pair(200, 0)
            "BLADE_ABYSS" -> Pair(0, 3)
            else -> return false
        }

        if (hero.gold < goldCost || hero.shards < shardsCost) return false

        var updatedHero = hero.copy(
            gold = hero.gold - goldCost,
            shards = hero.shards - shardsCost
        )

        if (relicId == "ELIXIR") {
            val newSanity = (updatedHero.sanity + 30).coerceAtMost(100)
            val newIsPsychosis = if (newSanity > 0) false else updatedHero.isPsychosis
            updatedHero = updatedHero.copy(sanity = newSanity, isPsychosis = newIsPsychosis)
            relicRepository.updateRelic(relic.copy(purchaseCount = relic.purchaseCount + 1))
        } else {
            relicRepository.updateRelic(relic.copy(isPurchased = true))
        }

        heroRepository.updateHero(updatedHero)
        return true
    }
}
