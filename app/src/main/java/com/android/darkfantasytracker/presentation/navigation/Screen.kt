package com.android.darkfantasytracker.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Hardware
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Hunt : Screen("hunt", "Охота", Icons.Default.GpsFixed)
    object Forge : Screen("forge", "Кузница", Icons.Default.Hardware)
    object Bestiary : Screen("bestiary", "Бестиарий", Icons.AutoMirrored.Filled.MenuBook)
    object Exile : Screen("exile", "Изгнанник", Icons.Default.Person)
}
