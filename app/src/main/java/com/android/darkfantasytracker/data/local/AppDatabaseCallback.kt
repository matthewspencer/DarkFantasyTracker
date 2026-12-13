package com.android.darkfantasytracker.data.local

import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.android.darkfantasytracker.data.local.entity.HeroEntity
import com.android.darkfantasytracker.data.local.entity.MonsterContractEntity
import com.android.darkfantasytracker.data.local.entity.QuestEntity
import com.android.darkfantasytracker.data.local.entity.RelicEntity
import com.android.darkfantasytracker.domain.engine.BattleEngine
import com.android.darkfantasytracker.domain.model.ContractStatus
import com.android.darkfantasytracker.domain.model.ContractTier
import com.android.darkfantasytracker.domain.model.QuestDifficulty
import com.android.darkfantasytracker.domain.model.QuestType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AppDatabaseCallback(
    private val databaseProvider: () -> AppDatabase
) : RoomDatabase.Callback() {

    override fun onCreate(db: SupportSQLiteDatabase) {
        super.onCreate(db)
        CoroutineScope(Dispatchers.IO).launch {
            val database = databaseProvider()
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

            database.monsterContractDao().insertContract(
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

            database.relicDao().insertRelics(
                listOf(
                    RelicEntity(id = "ELIXIR", isPurchased = false, purchaseCount = 0),
                    RelicEntity(id = "WHETSTONE", isPurchased = false, purchaseCount = 0),
                    RelicEntity(id = "BOOTS", isPurchased = false, purchaseCount = 0),
                    RelicEntity(id = "BLADE_ABYSS", isPurchased = false, purchaseCount = 0)
                )
            )
        }
    }

    override fun onOpen(db: SupportSQLiteDatabase) {
        super.onOpen(db)
        CoroutineScope(Dispatchers.IO).launch {
            val database = databaseProvider()
            val existingRelics = database.relicDao().getRelicsOnce()
            if (existingRelics.isEmpty()) {
                database.relicDao().insertRelics(
                    listOf(
                        RelicEntity(id = "ELIXIR", isPurchased = false, purchaseCount = 0),
                        RelicEntity(id = "WHETSTONE", isPurchased = false, purchaseCount = 0),
                        RelicEntity(id = "BOOTS", isPurchased = false, purchaseCount = 0),
                        RelicEntity(id = "BLADE_ABYSS", isPurchased = false, purchaseCount = 0)
                    )
                )
            }
        }
    }
}
