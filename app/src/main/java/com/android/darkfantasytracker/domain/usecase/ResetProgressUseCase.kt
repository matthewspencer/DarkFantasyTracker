package com.android.darkfantasytracker.domain.usecase

import com.android.darkfantasytracker.data.local.AppDatabase
import com.android.darkfantasytracker.data.local.entity.HeroEntity
import com.android.darkfantasytracker.data.local.entity.QuestEntity
import com.android.darkfantasytracker.domain.model.QuestDifficulty
import com.android.darkfantasytracker.domain.model.QuestType
import com.android.darkfantasytracker.domain.repository.OnboardingRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ResetProgressUseCase(
    private val database: AppDatabase,
    private val onboardingRepository: OnboardingRepository
) {
    suspend operator fun invoke() = withContext(Dispatchers.IO) {
        database.clearAllTables()
        onboardingRepository.resetPreferences()

        database.heroDao().insertHero(
            HeroEntity(
                id = 1,
                name = "Изгнанник",
                characterClass = "Рыцарь Скверны",
                level = 1,
                currentXp = 0,
                maxXp = 100,
                currentHp = 100,
                maxHp = 100,
                sanity = 100,
                gold = 50,
                shards = 5,
                isPsychosis = false
            )
        )

        val now = System.currentTimeMillis()
        database.questDao().insertQuests(
            listOf(
                QuestEntity(
                    title = "Утренний Ритуал Очищения",
                    description = "Выполнить утреннюю физическую разминку и выпить чистой воды.",
                    type = QuestType.DAILY_RITUAL,
                    difficulty = QuestDifficulty.EASY,
                    isCompleted = false,
                    createdAt = now - 3600000
                ),
                QuestEntity(
                    title = "Охота на Головастого Уродца",
                    description = "Завершить работу над сложным архитектурным модулем проекта.",
                    type = QuestType.BOUNTY,
                    difficulty = QuestDifficulty.HARD,
                    isCompleted = false,
                    createdAt = now - 1800000
                ),
                QuestEntity(
                    title = "Дыхание Бездны",
                    description = "Бесконечный скроллинг ленты новостей и соцсетей в рабочее время.",
                    type = QuestType.CORRUPTION,
                    difficulty = QuestDifficulty.MEDIUM,
                    isCompleted = false,
                    createdAt = now
                )
            )
        )
    }
}
