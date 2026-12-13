package com.android.darkfantasytracker.core.di

import com.android.darkfantasytracker.data.repository.DailyBattleStateRepositoryImpl
import com.android.darkfantasytracker.data.repository.HeroRepositoryImpl
import com.android.darkfantasytracker.data.repository.MonsterContractRepositoryImpl
import com.android.darkfantasytracker.data.repository.OnboardingRepositoryImpl
import com.android.darkfantasytracker.data.repository.QuestRepositoryImpl
import com.android.darkfantasytracker.data.repository.RelicRepositoryImpl
import com.android.darkfantasytracker.data.repository.StepRepositoryImpl
import com.android.darkfantasytracker.domain.repository.DailyBattleStateRepository
import com.android.darkfantasytracker.domain.repository.HeroRepository
import com.android.darkfantasytracker.domain.repository.MonsterContractRepository
import com.android.darkfantasytracker.domain.repository.OnboardingRepository
import com.android.darkfantasytracker.domain.repository.QuestRepository
import com.android.darkfantasytracker.domain.repository.RelicRepository
import com.android.darkfantasytracker.domain.repository.StepRepository
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val repositoryModule = module {
    single<HeroRepository> { HeroRepositoryImpl(get()) }
    single<QuestRepository> { QuestRepositoryImpl(get()) }
    single<MonsterContractRepository> { MonsterContractRepositoryImpl(get()) }
    single<DailyBattleStateRepository> { DailyBattleStateRepositoryImpl(get()) }
    single<StepRepository> { StepRepositoryImpl(androidContext(), get()) }
    single<OnboardingRepository> { OnboardingRepositoryImpl(androidContext()) }
    single<RelicRepository> { RelicRepositoryImpl(get()) }
}
