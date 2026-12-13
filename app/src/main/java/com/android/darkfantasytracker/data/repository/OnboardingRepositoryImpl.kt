package com.android.darkfantasytracker.data.repository

import android.content.Context
import com.android.darkfantasytracker.domain.repository.OnboardingRepository

class OnboardingRepositoryImpl(
    private val context: Context
) : OnboardingRepository {

    private val prefs = context.getSharedPreferences("dark_fantasy_onboarding_prefs", Context.MODE_PRIVATE)

    override fun isFirstLaunchCompleted(): Boolean {
        return prefs.getBoolean("is_first_launch_completed", false)
    }

    override fun setFirstLaunchCompleted(completed: Boolean) {
        prefs.edit().putBoolean("is_first_launch_completed", completed).apply()
    }

    override fun resetPreferences() {
        prefs.edit().clear().apply()
        context.getSharedPreferences("dark_fantasy_steps_prefs", Context.MODE_PRIVATE).edit().clear().apply()
    }
}
