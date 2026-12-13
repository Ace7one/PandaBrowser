package com.panda.browser.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowInsetsControllerCompat

private val DarkColorScheme = darkColorScheme(
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80,
)

private val LightColorScheme = lightColorScheme(
    primary = Purple40,
    secondary = PurpleGrey40,
    tertiary = Pink40,
)

@Composable
fun PandaBrowserTheme(
    themeMode: String = "SYSTEM",
    isAmoledBlack: Boolean = false,
    colorStyle: String = "MATERIAL_3",
    customAccentColor: Color = Purple40,
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val isSystemDark = isSystemInDarkTheme()
    val isDark = when (themeMode) {
        "LIGHT" -> false
        "DARK" -> true
        else -> isSystemDark
    }

    val context = LocalContext.current
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    window.isNavigationBarContrastEnforced = false
                }
                WindowInsetsControllerCompat(window, window.decorView).apply {
                    isAppearanceLightStatusBars = !isDark
                    isAppearanceLightNavigationBars = !isDark
                }
            }
        }
    }

    val baseScheme = when {
        colorStyle == "CUSTOM_ACCENT" -> {
            if (isDark) {
                darkColorScheme(
                    primary = customAccentColor,
                    secondary = customAccentColor.copy(alpha = 0.8f),
                    tertiary = customAccentColor.copy(alpha = 0.6f),
                    primaryContainer = customAccentColor.copy(alpha = 0.25f),
                    onPrimaryContainer = Color.White
                )
            } else {
                lightColorScheme(
                    primary = customAccentColor,
                    secondary = customAccentColor.copy(alpha = 0.85f),
                    tertiary = customAccentColor.copy(alpha = 0.7f),
                    primaryContainer = customAccentColor.copy(alpha = 0.15f),
                    onPrimaryContainer = customAccentColor
                )
            }
        }
        dynamicColor -> {
            if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        isDark -> DarkColorScheme
        else -> LightColorScheme
    }

    val finalColorScheme = if (isDark && isAmoledBlack) {
        baseScheme.copy(
            surface = Color.Black,
            background = Color.Black,
            surfaceContainer = Color(0xFF0A0A0A),
            surfaceContainerLow = Color(0xFF000000),
            surfaceContainerHigh = Color(0xFF141414),
            surfaceContainerHighest = Color(0xFF1E1E1E),
            surfaceVariant = Color(0xFF121212),
            onSurface = Color(0xFFEEEEEE),
            onBackground = Color(0xFFEEEEEE)
        )
    } else {
        baseScheme
    }

    MaterialTheme(
        colorScheme = finalColorScheme,
        typography = Typography,
        content = content
    )
}
