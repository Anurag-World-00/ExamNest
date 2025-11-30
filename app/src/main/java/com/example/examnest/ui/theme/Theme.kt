package com.example.examnest.ui.theme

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

// ---------------- Custom Color Schemes ---------------- //

val LightColors = lightColorScheme(
    primary = ButtonBlack,
    background = BgLightSecondary,
    surface = CardWhite,
    onPrimary = TextOnPrimary,
    onSurface = TextBlack
)

// ---------------- Dark Theme ----------------
val DarkColors = darkColorScheme(
    primary = ButtonBlack,
    background = BgDark,
    surface = SurfaceDark,
    onPrimary = TextOnPrimary,
    onSurface = TextWhite
)


// ---------------- Theme Function ---------------- //

@Composable
fun ExamNestTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {

    // 🔥 Apply dynamic colors only for Android 12+
    val colorScheme =
        if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context)
            else dynamicLightColorScheme(context)
        } else {
            if (darkTheme) DarkColors else LightColors
        }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
