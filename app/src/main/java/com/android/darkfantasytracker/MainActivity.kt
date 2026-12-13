package com.android.darkfantasytracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.android.darkfantasytracker.core.theme.DarkFantasyTrackerTheme
import com.android.darkfantasytracker.domain.repository.OnboardingRepository
import com.android.darkfantasytracker.presentation.navigation.MainNavigation
import com.android.darkfantasytracker.presentation.onboarding.OnboardingIntroScreen
import org.koin.android.ext.android.inject

class MainActivity : ComponentActivity() {

    private val onboardingRepository: OnboardingRepository by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DarkFantasyTrackerTheme {
                var isFirstLaunchCompleted by remember {
                    mutableStateOf(onboardingRepository.isFirstLaunchCompleted())
                }

                if (!isFirstLaunchCompleted) {
                    OnboardingIntroScreen(
                        onOnboardingFinished = {
                            isFirstLaunchCompleted = true
                        }
                    )
                } else {
                    MainNavigation(
                        onResetProgress = {
                            isFirstLaunchCompleted = false
                        }
                    )
                }
            }
        }
    }
}
