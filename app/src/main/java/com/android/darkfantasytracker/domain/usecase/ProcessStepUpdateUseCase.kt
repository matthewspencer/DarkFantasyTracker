package com.android.darkfantasytracker.domain.usecase

import com.android.darkfantasytracker.domain.engine.BattleEngine
import com.android.darkfantasytracker.domain.model.ContractStatus
import com.android.darkfantasytracker.domain.model.DailyBattleState
import com.android.darkfantasytracker.domain.repository.DailyBattleStateRepository
import com.android.darkfantasytracker.domain.repository.HeroRepository
import com.android.darkfantasytracker.domain.repository.MonsterContractRepository
import com.android.darkfantasytracker.domain.repository.RelicRepository
import kotlinx.coroutines.flow.firstOrNull

class ProcessStepUpdateUseCase(
    private val contractRepository: MonsterContractRepository,
    private val dailyStateRepository: DailyBattleStateRepository,
    private val heroRepository: HeroRepository,
    private val relicRepository: RelicRepository
) {
    suspend operator fun invoke(stepsToday: Int) {
        val todayEpoch = BattleEngine.getCurrentEpochDay()
        var dailyState = dailyStateRepository.getStateOnce(todayEpoch)
            ?: DailyBattleState(epochDay = todayEpoch)

        dailyState = dailyState.copy(stepsCount = stepsToday)

        val contract = contractRepository.getContractOnce()
        if (contract != null) {
            val relics = relicRepository.getRelicsOnce()
            val hasBladeOfAbyss = relics.find { it.id == "BLADE_ABYSS" }?.isPurchased == true

            val (deltaDamage, newTotalStepDamage) = BattleEngine.calculateStepDamageDelta(
                stepsToday = stepsToday,
                directStepDamageDealt = dailyState.directStepDamageDealt,
                hasBladeOfAbyss = hasBladeOfAbyss
            )

            if (deltaDamage > 0) {
                dailyState = dailyState.copy(directStepDamageDealt = newTotalStepDamage)

                if (contract.status == ContractStatus.ACTIVE) {
                    val newHp = (contract.currentHp - deltaDamage).coerceAtLeast(0)
                    if (newHp == 0) {
                        contractRepository.updateContract(
                            contract.copy(
                                currentHp = 0,
                                status = ContractStatus.CAMP_REST
                            )
                        )
                        val hero = heroRepository.getHero().firstOrNull()
                        if (hero != null) {
                            heroRepository.updateHero(hero.copy(gold = hero.gold + contract.goldReward))
                        }
                    } else {
                        contractRepository.updateContract(contract.copy(currentHp = newHp))
                    }
                } else if (contract.status == ContractStatus.CAMP_REST) {
                    val hero = heroRepository.getHero().firstOrNull()
                    if (hero != null) {
                        val bonusGold = 10
                        val newSanity = (hero.sanity + 5).coerceAtMost(100)
                        heroRepository.updateHero(hero.copy(gold = hero.gold + bonusGold, sanity = newSanity))
                    }
                }
            }
        }

        dailyStateRepository.insertState(dailyState)
    }
}
