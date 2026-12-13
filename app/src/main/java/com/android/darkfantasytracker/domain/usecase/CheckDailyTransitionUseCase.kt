package com.android.darkfantasytracker.domain.usecase

import com.android.darkfantasytracker.domain.engine.BattleEngine
import com.android.darkfantasytracker.domain.model.ContractStatus
import com.android.darkfantasytracker.domain.repository.DailyBattleStateRepository
import com.android.darkfantasytracker.domain.repository.HeroRepository
import com.android.darkfantasytracker.domain.repository.MonsterContractRepository
import kotlinx.coroutines.flow.firstOrNull

class CheckDailyTransitionUseCase(
    private val contractRepository: MonsterContractRepository,
    private val dailyStateRepository: DailyBattleStateRepository,
    private val heroRepository: HeroRepository
) {
    suspend operator fun invoke() {
        val todayEpoch = BattleEngine.getCurrentEpochDay()
        val yesterdayEpoch = todayEpoch - 1

        val yesterdayState = dailyStateRepository.getStateOnce(yesterdayEpoch)
        val contract = contractRepository.getContractOnce()

        if (yesterdayState != null && !yesterdayState.isNightPenaltyProcessed) {
            if (contract != null && contract.status == ContractStatus.ACTIVE) {
                if (yesterdayState.tasksCompletedCount == 0 && yesterdayState.stepsCount < 2000) {
                    val hero = heroRepository.getHero().firstOrNull()
                    if (hero != null) {
                        val newHp = (hero.currentHp - 15).coerceAtLeast(1)
                        val newSanity = (hero.sanity - 10).coerceAtLeast(0)
                        val isPsychosis = hero.isPsychosis || (newSanity == 0)
                        heroRepository.updateHero(
                            hero.copy(
                                currentHp = newHp,
                                sanity = newSanity,
                                isPsychosis = isPsychosis
                            )
                        )
                    }
                }
            }
            dailyStateRepository.updateState(yesterdayState.copy(isNightPenaltyProcessed = true))
        }

        if (contract != null && contract.status != ContractStatus.FAILED) {
            if (todayEpoch >= contract.startDateEpochDay + contract.durationDays) {
                if (contract.status == ContractStatus.ACTIVE) {
                    contractRepository.updateContract(contract.copy(status = ContractStatus.FAILED))
                    val hero = heroRepository.getHero().firstOrNull()
                    if (hero != null) {
                        val newSanity = (hero.sanity - 15).coerceAtLeast(0)
                        heroRepository.updateHero(
                            hero.copy(
                                sanity = newSanity,
                                isPsychosis = hero.isPsychosis || (newSanity == 0)
                            )
                        )
                    }
                }
            }
        }
    }
}
