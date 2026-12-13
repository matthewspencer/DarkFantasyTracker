package com.android.darkfantasytracker.domain.model

enum class ContractTier(
    val title: String,
    val durationDays: Int,
    val maxHp: Int,
    val goldReward: Int
) {
    SCOUT("Разведка", 3, 400, 100),
    ELITE("Элитная тварь", 5, 700, 200),
    BOSS("Владыка Бездны", 7, 1050, 450)
}
