package com.android.darkfantasytracker.core.di

import androidx.room.Room
import com.android.darkfantasytracker.data.local.AppDatabase
import com.android.darkfantasytracker.data.local.entity.HeroEntity
import com.android.darkfantasytracker.data.local.entity.MonsterContractEntity
import com.android.darkfantasytracker.data.local.entity.QuestEntity
import com.android.darkfantasytracker.data.local.entity.RelicEntity
import com.android.darkfantasytracker.domain.engine.BattleEngine
import com.android.darkfantasytracker.domain.model.ContractStatus
import com.android.darkfantasytracker.domain.model.ContractTier
import com.android.darkfantasytracker.domain.model.QuestDifficulty
import com.android.darkfantasytracker.domain.model.QuestType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val databaseModule = module {
    single {
        val db = Room.databaseBuilder(
            androidContext(),
            AppDatabase::class.java,
            "dark_fantasy_tracker.db"
        )
        .fallbackToDestructiveMigration()
        .build()

        runBlocking(Dispatchers.IO) {
            if (db.heroDao().getHeroOnce() == null) {
                db.heroDao().insertHero(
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
            }
            if (db.questDao().getQuestsOnce().isEmpty()) {
                val now = System.currentTimeMillis()
                db.questDao().insertQuests(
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
            if (db.monsterContractDao().getContractOnce() == null) {
                db.monsterContractDao().insertContract(
                    MonsterContractEntity(
                        id = 1,
                        name = "Тень Склепа",
                        tier = ContractTier.SCOUT,
                        maxHp = ContractTier.SCOUT.maxHp,
                        currentHp = ContractTier.SCOUT.maxHp,
                        baseArmorPercent = 80,
                        startDateEpochDay = BattleEngine.getCurrentEpochDay(),
                        durationDays = ContractTier.SCOUT.durationDays,
                        status = ContractStatus.ACTIVE,
                        goldReward = ContractTier.SCOUT.goldReward
                    )
                )
            }
            if (db.relicDao().getRelicsOnce().isEmpty()) {
                db.relicDao().insertRelics(
                    listOf(
                        RelicEntity(id = "ELIXIR", isPurchased = false, purchaseCount = 0),
                        RelicEntity(id = "WHETSTONE", isPurchased = false, purchaseCount = 0),
                        RelicEntity(id = "BOOTS", isPurchased = false, purchaseCount = 0),
                        RelicEntity(id = "BLADE_ABYSS", isPurchased = false, purchaseCount = 0)
                    )
                )
            }
        }

        db
    }

    single { get<AppDatabase>().heroDao() }
    single { get<AppDatabase>().questDao() }
    single { get<AppDatabase>().monsterContractDao() }
    single { get<AppDatabase>().dailyBattleStateDao() }
    single { get<AppDatabase>().relicDao() }
}
