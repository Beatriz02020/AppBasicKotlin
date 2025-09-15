package com.example.appbasickotlin.ui.theme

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
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val BookstoreDarkColorScheme = darkColorScheme(
    primary = BookBlue80,
    onPrimary = BookDark,
    primaryContainer = BookBlue40,
    onPrimaryContainer = BookWhite,
    secondary = BookGreen80,
    onSecondary = BookDark,
    secondaryContainer = BookGreen40,
    onSecondaryContainer = BookWhite,
    tertiary = BookAmber80,
    onTertiary = BookDark,
    background = BookDark,
    onBackground = BookWhite,
    surface = BookGrey40,
    onSurface = BookWhite,
    surfaceVariant = BookGrey80,
    onSurfaceVariant = BookDark,
    error = ErrorRed,
    onError = BookWhite
)

private val BookstoreLightColorScheme = lightColorScheme(
    primary = BookBlue40,
    onPrimary = BookWhite,
    primaryContainer = BookBlue80,
    onPrimaryContainer = BookDark,
    secondary = BookGreen40,
    onSecondary = BookWhite,
    secondaryContainer = BookGreen80,
    onSecondaryContainer = BookDark,
    tertiary = AccentOrange,
    onTertiary = BookWhite,
    background = BookWhite,
    onBackground = BookDark,
    surface = BookWhite,
    onSurface = BookDark,
    surfaceVariant = BookGrey80,
    onSurfaceVariant = BookGrey40,
    outline = BookGrey40,
    error = ErrorRed,
    onError = BookWhite,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002)
)

@Composable
fun AppBasicKotlinTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false, // Desabilitado para usar nossa paleta personalizada
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> BookstoreDarkColorScheme
        else -> BookstoreLightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}