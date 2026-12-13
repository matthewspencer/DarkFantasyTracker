package com.android.darkfantasytracker.core.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

val StrictShapes = Shapes(
    extraSmall = RoundedCornerShape(2.dp),
    small = RoundedCornerShape(2.dp),
    medium = RoundedCornerShape(3.dp),
    large = RoundedCornerShape(4.dp),
    extraLarge = RoundedCornerShape(4.dp)
)

val DarkFantasyColorScheme = darkColorScheme(
    primary = BloodyPrimary,
    onPrimary = BloodyOnPrimary,
    primaryContainer = BloodyPrimaryContainer,
    onPrimaryContainer = BloodyOnPrimary,
    secondary = IcySecondary,
    onSecondary = IcyOnSecondary,
    secondaryContainer = IcySecondaryContainer,
    onSecondaryContainer = HighContrastWhite,
    tertiary = IcySecondary,
    onTertiary = IcyOnSecondary,
    background = DeepObsidianBackground,
    onBackground = HighContrastWhite,
    surface = DarkGraphiteSurface,
    onSurface = MainReadableText,
    surfaceVariant = DarkGraphiteSurfaceVariant,
    onSurfaceVariant = SecondaryCaptionText,
    outline = SharpOutline,
    outlineVariant = SharpOutline
)

@Composable
fun DarkFantasyTrackerTheme(
    content: @Composable () -> Unit
) {
    val colorScheme = DarkFantasyColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val context = view.context
            if (context is Activity) {
                context.window.statusBarColor = colorScheme.background.toArgb()
                WindowCompat.getInsetsController(context.window, view).isAppearanceLightStatusBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = DarkFantasyTypography,
        shapes = StrictShapes,
        content = content
    )
}
