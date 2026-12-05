package ca.georgebrown.keags.a3074project.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = DarkAmberPrimary,
    primaryContainer = DarkAmberPrimaryContainer,
    secondary = DarkEspressoSecondary,
    secondaryContainer = DarkEspressoSecondaryContainer,
    tertiary = WarmTertiary,
    background = DarkBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface
)

private val LightColorScheme = lightColorScheme(
    primary = AmberPrimary,
    primaryContainer = AmberPrimaryContainer,
    secondary = EspressoSecondary,
    secondaryContainer = EspressoSecondaryContainer,
    tertiary = WarmTertiary,
    background = WarmBackground,
    surface = WarmSurface,
    onSurface = WarmOnSurface
)

@Composable
fun _3074ProjectTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color defaults to false so our custom Warm Amber & Espresso palette shines through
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
