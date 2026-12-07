package com.example.bandamap.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = BloodRed,
    onPrimary = BoneWhite,
    primaryContainer = BloodRedHover,
    onPrimaryContainer = BoneWhite,
    secondary = BloodRed,
    onSecondary = InkBackground,
    secondaryContainer = AsphaltSurface,
    onSecondaryContainer = BoneWhite,
    tertiary = BoneWhite,
    onTertiary = InkBackground,
    background = InkBackground,
    onBackground = BoneWhite,
    surface = AsphaltSurface,
    onSurface = BoneWhite,
    surfaceVariant = AsphaltCard,
    onSurfaceVariant = BoneWhite,
    error = Color(0xFFCF6679),
    onError = InkBackground,
    errorContainer = Color(0xFFB3261E),
    onErrorContainer = BoneWhite
)

private val LightColorScheme = lightColorScheme(
    primary = BloodRed,
    onPrimary = BoneWhite,
    primaryContainer = BloodRedHover,
    onPrimaryContainer = BoneWhite,
    secondary = BloodRed,
    onSecondary = BoneWhite,
    secondaryContainer = AsphaltSurface,
    onSecondaryContainer = InkBackground,
    tertiary = InkBackground,
    onTertiary = BoneWhite,
    background = BoneWhite,
    onBackground = InkBackground,
    surface = BoneWhite,
    onSurface = InkBackground,
    surfaceVariant = AshGray,
    onSurfaceVariant = InkBackground,
    error = Color(0xFFB3261E),
    onError = BoneWhite,
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B)
)

@Composable
fun BandaMapTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
