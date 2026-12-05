package com.nexa.assistant.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

data class NexaPalette(val id: String, val name: String, val a: Color, val b: Color, val c: Color)

val PALETTES = listOf(
    NexaPalette("neon", "Neon", Color(0xFF22D3EE), Color(0xFF7C4DFF), Color(0xFF3B82F6)),
    NexaPalette("aurora", "Aurora", Color(0xFF34D399), Color(0xFF22D3EE), Color(0xFF3B82F6)),
    NexaPalette("sunset", "Sunset", Color(0xFFFB923C), Color(0xFFF43F5E), Color(0xFFA855F7)),
    NexaPalette("ice", "Ice", Color(0xFF93C5FD), Color(0xFFC4B5FD), Color(0xFF67E8F9))
)

val LocalPalette = staticCompositionLocalOf { PALETTES[0] }
val LocalAnimations = staticCompositionLocalOf { true }
val LocalHaptics = staticCompositionLocalOf { true }

private fun darkScheme(p: NexaPalette) = darkColorScheme(
    primary = p.a,
    onPrimary = Color(0xFF00151A),
    primaryContainer = Color(0xFF0F2A3A),
    onPrimaryContainer = Color(0xFFD6F6FF),
    secondary = p.b,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF241C52),
    onSecondaryContainer = Color(0xFFE6DEFF),
    tertiary = p.c,
    background = Color(0xFF05060A),
    onBackground = Color(0xFFE9EDFF),
    surface = Color(0xFF0D1018),
    onSurface = Color(0xFFE9EDFF),
    surfaceVariant = Color(0xFF161B2A),
    onSurfaceVariant = Color(0xFFA9B2D0),
    outline = Color(0xFF3A4366),
    outlineVariant = Color(0xFF232A45),
    error = Color(0xFFFF6B7A),
    errorContainer = Color(0xFF3E1822),
    onErrorContainer = Color(0xFFFFD9DE)
)

private fun lightScheme(p: NexaPalette) = lightColorScheme(
    primary = Color(0xFF0E7490),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFCFF6FF),
    onPrimaryContainer = Color(0xFF00363D),
    secondary = Color(0xFF5B3FD6),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE6DEFF),
    onSecondaryContainer = Color(0xFF21005D),
    tertiary = p.c,
    background = Color(0xFFF3F5FF),
    onBackground = Color(0xFF0B1020),
    surface = Color.White,
    onSurface = Color(0xFF0B1020),
    surfaceVariant = Color(0xFFE4E8FA),
    onSurfaceVariant = Color(0xFF454C6B),
    outline = Color(0xFF8089B0),
    outlineVariant = Color(0xFFD0D5EE),
    error = Color(0xFFBA1A2B),
    errorContainer = Color(0xFFFFDADF),
    onErrorContainer = Color(0xFF410009)
)

@Composable
fun NexaTheme(
    mode: String,
    paletteId: String,
    animations: Boolean,
    haptics: Boolean,
    content: @Composable () -> Unit
) {
    val dark = when (mode) {
        "light" -> false
        "system" -> isSystemInDarkTheme()
        else -> true
    }
    val palette = PALETTES.firstOrNull { it.id == paletteId } ?: PALETTES[0]
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !dark
                controller.isAppearanceLightNavigationBars = !dark
            }
        }
    }
    CompositionLocalProvider(
        LocalPalette provides palette,
        LocalAnimations provides animations,
        LocalHaptics provides haptics
    ) {
        MaterialTheme(colorScheme = if (dark) darkScheme(palette) else lightScheme(palette), content = content)
    }
}
