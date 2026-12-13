package com.android.darkfantasytracker.core.di

import com.android.darkfantasytracker.domain.usecase.BuyRelicUseCase
import com.android.darkfantasytracker.domain.usecase.CheckDailyTransitionUseCase
import com.android.darkfantasytracker.domain.usecase.CheckStepPermissionUseCase
import com.android.darkfantasytracker.domain.usecase.CompleteQuestUseCase
import com.android.darkfantasytracker.domain.usecase.GetHeroUseCase
import com.android.darkfantasytracker.domain.usecase.GetQuestsUseCase
import com.android.darkfantasytracker.domain.usecase.GetRelicsUseCase
import com.android.darkfantasytracker.domain.usecase.ProcessStepUpdateUseCase
import com.android.darkfantasytracker.domain.usecase.ResetProgressUseCase
import com.android.darkfantasytracker.domain.usecase.SelectContractUseCase
import com.android.darkfantasytracker.domain.usecase.SyncStepsUseCase
import org.koin.dsl.module

val useCaseModule = module {
    factory { GetHeroUseCase(get()) }
    factory { GetQuestsUseCase(get()) }
    factory { CompleteQuestUseCase(get(), get(), get(), get(), get()) }
    factory { ProcessStepUpdateUseCase(get(), get(), get(), get()) }
    factory { SelectContractUseCase(get()) }
    factory { CheckDailyTransitionUseCase(get(), get(), get()) }
    factory { SyncStepsUseCase(get()) }
    factory { CheckStepPermissionUseCase(get()) }
    factory { ResetProgressUseCase(get(), get()) }
    factory { GetRelicsUseCase(get()) }
    factory { BuyRelicUseCase(get(), get()) }
}
