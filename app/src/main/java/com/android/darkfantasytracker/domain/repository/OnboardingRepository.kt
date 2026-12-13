package com.android.darkfantasytracker.domain.repository

interface OnboardingRepository {
    fun isFirstLaunchCompleted(): Boolean
    fun setFirstLaunchCompleted(completed: Boolean = true)
    fun resetPreferences()
}
