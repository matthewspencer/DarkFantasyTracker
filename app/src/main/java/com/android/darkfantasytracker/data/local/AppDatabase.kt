package com.android.darkfantasytracker.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.android.darkfantasytracker.data.local.dao.DailyBattleStateDao
import com.android.darkfantasytracker.data.local.dao.HeroDao
import com.android.darkfantasytracker.data.local.dao.MonsterContractDao
import com.android.darkfantasytracker.data.local.dao.QuestDao
import com.android.darkfantasytracker.data.local.dao.RelicDao
import com.android.darkfantasytracker.data.local.entity.DailyBattleStateEntity
import com.android.darkfantasytracker.data.local.entity.HeroEntity
import com.android.darkfantasytracker.data.local.entity.MonsterContractEntity
import com.android.darkfantasytracker.data.local.entity.QuestEntity
import com.android.darkfantasytracker.data.local.entity.RelicEntity

@Database(
    entities = [
        HeroEntity::class,
        QuestEntity::class,
        MonsterContractEntity::class,
        DailyBattleStateEntity::class,
        RelicEntity::class
    ],
    version = 3,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun heroDao(): HeroDao
    abstract fun questDao(): QuestDao
    abstract fun monsterContractDao(): MonsterContractDao
    abstract fun dailyBattleStateDao(): DailyBattleStateDao
    abstract fun relicDao(): RelicDao
}
