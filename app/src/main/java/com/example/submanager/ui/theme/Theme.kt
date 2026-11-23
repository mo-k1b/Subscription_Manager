package com.example.submanager.ui.theme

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
    primary = PrimaryGreen,
    onPrimary = TextDark,
    primaryContainer = PrimaryGreenPressed,
    onPrimaryContainer = TextDark,
    secondary = EditBlue,
    onSecondary = TextDark,
    error = DeleteLogoutRed,
    onError = TextDark,
    background = BgDark,
    onBackground = TextDark,
    surface = Color(0xFF2D3748),
    onSurface = TextDark,
    onSurfaceVariant = SecondaryText
)

private val LightColorScheme = lightColorScheme(
    primary = PrimaryGreen,
    onPrimary = Color.White,
    primaryContainer = PrimaryGreenPressed,
    onPrimaryContainer = Color.White,
    secondary = EditBlue,
    onSecondary = Color.White,
    error = DeleteLogoutRed,
    onError = Color.White,
    background = BgLight,
    onBackground = TextLight,
    surface = Color.White,
    onSurface = TextLight,
    onSurfaceVariant = SecondaryText
)

@Composable
fun SubscriptionManagerTheme(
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
