package com.android.darkfantasytracker.domain.usecase

import com.android.darkfantasytracker.domain.engine.BattleEngine
import com.android.darkfantasytracker.domain.model.ContractStatus
import com.android.darkfantasytracker.domain.model.DailyBattleState
import com.android.darkfantasytracker.domain.model.Hero
import com.android.darkfantasytracker.domain.model.QuestDifficulty
import com.android.darkfantasytracker.domain.model.QuestType
import com.android.darkfantasytracker.domain.repository.DailyBattleStateRepository
import com.android.darkfantasytracker.domain.repository.HeroRepository
import com.android.darkfantasytracker.domain.repository.MonsterContractRepository
import com.android.darkfantasytracker.domain.repository.QuestRepository
import com.android.darkfantasytracker.domain.repository.RelicRepository
import kotlinx.coroutines.flow.firstOrNull

class CompleteQuestUseCase(
    private val heroRepository: HeroRepository,
    private val questRepository: QuestRepository,
    private val contractRepository: MonsterContractRepository,
    private val dailyStateRepository: DailyBattleStateRepository,
    private val relicRepository: RelicRepository
) {
    suspend operator fun invoke(questId: Long, isCompleted: Boolean) {
        val quest = questRepository.getQuestById(questId) ?: return
        val currentHero = heroRepository.getHero().firstOrNull() ?: return

        val updatedQuest = quest.copy(isCompleted = isCompleted)
        questRepository.updateQuest(updatedQuest)

        if (isCompleted) {
            val todayEpoch = BattleEngine.getCurrentEpochDay()
            var dailyState = dailyStateRepository.getStateOnce(todayEpoch)
                ?: DailyBattleState(epochDay = todayEpoch)

            dailyState = dailyState.copy(tasksCompletedCount = dailyState.tasksCompletedCount + 1)
            dailyStateRepository.insertState(dailyState)

            val contract = contractRepository.getContractOnce()
            var bonusGoldFromCamp = 0
            var bonusSanityFromCamp = 0

            if (contract != null) {
                val relics = relicRepository.getRelicsOnce()
                val hasBoots = relics.find { it.id == "BOOTS" }?.isPurchased == true
                val hasWhetstone = relics.find { it.id == "WHETSTONE" }?.isPurchased == true

                val effectiveArmor = BattleEngine.calculateEffectiveArmor(
                    stepsToday = dailyState.stepsCount,
                    baseArmorPercent = contract.baseArmorPercent,
                    hasBoots = hasBoots
                )
                val baseDamage = BattleEngine.getTaskBaseDamage(quest.type, quest.difficulty)
                val taskDamage = BattleEngine.calculateTaskDamage(
                    baseDamage = baseDamage,
                    effectiveArmorPercent = effectiveArmor,
                    hasWhetstone = hasWhetstone
                )

                if (contract.status == ContractStatus.ACTIVE && taskDamage > 0) {
                    val newHp = (contract.currentHp - taskDamage).coerceAtLeast(0)
                    if (newHp == 0) {
                        contractRepository.updateContract(
                            contract.copy(
                                currentHp = 0,
                                status = ContractStatus.CAMP_REST
                            )
                        )
                        bonusGoldFromCamp += contract.goldReward
                    } else {
                        contractRepository.updateContract(contract.copy(currentHp = newHp))
                    }
                } else if (contract.status == ContractStatus.CAMP_REST && quest.type != QuestType.CORRUPTION) {
                    bonusGoldFromCamp += 10
                    bonusSanityFromCamp += 5
                }
            }

            val updatedHero = processQuestRewardOrPenalty(
                hero = currentHero,
                type = quest.type,
                difficulty = quest.difficulty,
                bonusGold = bonusGoldFromCamp,
                bonusSanity = bonusSanityFromCamp
            )
            heroRepository.updateHero(updatedHero)
        }
    }

    private fun processQuestRewardOrPenalty(
        hero: Hero,
        type: QuestType,
        difficulty: QuestDifficulty,
        bonusGold: Int,
        bonusSanity: Int
    ): Hero {
        return when (type) {
            QuestType.DAILY_RITUAL, QuestType.BOUNTY -> {
                val baseExp = when (difficulty) {
                    QuestDifficulty.EASY -> 25
                    QuestDifficulty.MEDIUM -> 50
                    QuestDifficulty.HARD -> 100
                }
                val expMultiplier = if (hero.isPsychosis) 0.5f else 1.0f
                val earnedExp = (baseExp * expMultiplier).toInt()

                val earnedGold = when (difficulty) {
                    QuestDifficulty.EASY -> 10
                    QuestDifficulty.MEDIUM -> 25
                    QuestDifficulty.HARD -> 50
                }

                val sanityRestored = when (difficulty) {
                    QuestDifficulty.EASY -> 5
                    QuestDifficulty.MEDIUM -> 10
                    QuestDifficulty.HARD -> 15
                } + bonusSanity

                val newSanity = (hero.sanity + sanityRestored).coerceAtMost(100)
                var newIsPsychosis = hero.isPsychosis
                if (newSanity > 0) {
                    newIsPsychosis = false
                }

                var newXp = hero.currentXp + earnedExp
                var newLevel = hero.level
                var newMaxXp = hero.maxXp
                var newHp = hero.currentHp
                var newMaxHp = hero.maxHp

                while (newXp >= newMaxXp) {
                    newXp -= newMaxXp
                    newLevel++
                    newMaxXp = newLevel * 100
                    newMaxHp += 10
                    newHp = newMaxHp
                }

                hero.copy(
                    level = newLevel,
                    currentXp = newXp,
                    maxXp = newMaxXp,
                    currentHp = newHp,
                    maxHp = newMaxHp,
                    sanity = newSanity,
                    gold = hero.gold + earnedGold + bonusGold,
                    isPsychosis = newIsPsychosis
                )
            }
            QuestType.CORRUPTION -> {
                val hpPenalty = when (difficulty) {
                    QuestDifficulty.EASY -> 10
                    QuestDifficulty.MEDIUM -> 20
                    QuestDifficulty.HARD -> 35
                }

                val sanityPenalty = when (difficulty) {
                    QuestDifficulty.EASY -> 15
                    QuestDifficulty.MEDIUM -> 25
                    QuestDifficulty.HARD -> 40
                }

                val newHp = (hero.currentHp - hpPenalty).coerceAtLeast(1)
                val newSanity = (hero.sanity - sanityPenalty).coerceAtLeast(0)
                val newIsPsychosis = hero.isPsychosis || (newSanity == 0)

                hero.copy(
                    currentHp = newHp,
                    sanity = newSanity,
                    isPsychosis = newIsPsychosis
                )
            }
        }
    }
}
