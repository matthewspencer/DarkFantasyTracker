package com.android.darkfantasytracker.core.di

import com.android.darkfantasytracker.presentation.bestiary.BestiaryViewModel
import com.android.darkfantasytracker.presentation.exile.ExileViewModel
import com.android.darkfantasytracker.presentation.forge.ForgeViewModel
import com.android.darkfantasytracker.presentation.home.HomeViewModel
import com.android.darkfantasytracker.presentation.onboarding.OnboardingViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val viewModelModule = module {
    viewModelOf(::HomeViewModel)
    viewModelOf(::OnboardingViewModel)
    viewModelOf(::ForgeViewModel)
    viewModelOf(::BestiaryViewModel)
    viewModelOf(::ExileViewModel)
}
