package com.android.darkfantasytracker.domain.usecase

import com.android.darkfantasytracker.domain.engine.BattleEngine
import com.android.darkfantasytracker.domain.model.ContractStatus
import com.android.darkfantasytracker.domain.model.ContractTier
import com.android.darkfantasytracker.domain.model.MonsterContract
import com.android.darkfantasytracker.domain.repository.MonsterContractRepository

class SelectContractUseCase(
    private val contractRepository: MonsterContractRepository
) {
    suspend operator fun invoke(tier: ContractTier) {
        val name = when (tier) {
            ContractTier.SCOUT -> listOf("Тень Склепа", "Гончая Бездны", "Уродливый Вурдалак").random()
            ContractTier.ELITE -> listOf("Костяной Голем", "Оскверненный Палач", "Ведьма Руин").random()
            ContractTier.BOSS -> listOf("Владыка Бездны", "Древний Демон", "Пожиратель Миров").random()
        }

        val contract = MonsterContract(
            id = 1,
            name = name,
            tier = tier,
            maxHp = tier.maxHp,
            currentHp = tier.maxHp,
            baseArmorPercent = 80,
            startDateEpochDay = BattleEngine.getCurrentEpochDay(),
            durationDays = tier.durationDays,
            status = ContractStatus.ACTIVE,
            goldReward = tier.goldReward
        )

        contractRepository.insertContract(contract)
    }
}
