package com.android.darkfantasytracker.domain.engine

import com.android.darkfantasytracker.domain.model.QuestDifficulty
import com.android.darkfantasytracker.domain.model.QuestType

object BattleEngine {

    fun calculateEffectiveArmor(stepsToday: Int, baseArmorPercent: Int = 80, hasBoots: Boolean = false): Int {
        val multiplier = if (hasBoots) 1.25 else 1.0
        val armorReduction = ((stepsToday / 100) * multiplier).toInt().coerceAtMost(baseArmorPercent)
        return (baseArmorPercent - armorReduction).coerceAtLeast(0)
    }

    fun calculateTaskDamage(baseDamage: Int, effectiveArmorPercent: Int, hasWhetstone: Boolean = false): Int {
        if (baseDamage <= 0) return 0
        val armorMultiplier = (100 - effectiveArmorPercent) / 100.0
        val raw = baseDamage * armorMultiplier
        val boosted = if (hasWhetstone) raw * 1.15 else raw
        return boosted.toInt().coerceAtLeast(1)
    }

    fun calculateStepsForZeroArmor(stepsToday: Int, baseArmorPercent: Int = 80, hasBoots: Boolean = false): Int {
        val effectiveReductionPer100 = if (hasBoots) 1.25 else 1.0
        val stepsNeededForTotalReduction = (baseArmorPercent / effectiveReductionPer100 * 100).toInt()
        return (stepsNeededForTotalReduction - stepsToday).coerceAtLeast(0)
    }

    fun calculateStepDamageDelta(stepsToday: Int, directStepDamageDealt: Int, hasBladeOfAbyss: Boolean = false): Pair<Int, Int> {
        val damagePerThousand = if (hasBladeOfAbyss) 25 else 15
        val totalExpectedStepDamage = (stepsToday / 1000) * damagePerThousand
        val delta = (totalExpectedStepDamage - directStepDamageDealt).coerceAtLeast(0)
        return Pair(delta, totalExpectedStepDamage)
    }

    fun getTaskBaseDamage(questType: QuestType, difficulty: QuestDifficulty): Int {
        return when (questType) {
            QuestType.DAILY_RITUAL -> 50
            QuestType.BOUNTY -> when (difficulty) {
                QuestDifficulty.EASY -> 60
                QuestDifficulty.MEDIUM -> 100
                QuestDifficulty.HARD -> 150
            }
            QuestType.CORRUPTION -> 0
        }
    }

    fun getCurrentEpochDay(): Long {
        return System.currentTimeMillis() / (1000 * 60 * 60 * 24)
    }
}
