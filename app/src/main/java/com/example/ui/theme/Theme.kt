package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.example.core.ThemeMode

@Immutable
data class GlassTokens(
  val isDark: Boolean,
  val backdrop: Color,
  val glassSurface: Color,
  val glassElevated: Color,
  val borderTop: Color,
  val borderBottom: Color,
  val navPill: Color,
  val scrimGradientEnd: Color,
)

val LocalGlassTokens =
  staticCompositionLocalOf {
    GlassTokens(
      isDark = true,
      backdrop = ObsidianBackground,
      glassSurface = ObsidianGlass,
      glassElevated = ObsidianGlassElevated,
      borderTop = ObsidianBorderTop,
      borderBottom = ObsidianBorderBottom,
      navPill = Color(0x337DD3FC),
      scrimGradientEnd = Color(0xCC06080D),
    )
  }

private val LuminaDarkColorScheme =
  darkColorScheme(
    primary = IceCyan,
    onPrimary = Color(0xFF06131F),
    primaryContainer = Color(0xFF172B3F),
    onPrimaryContainer = IceCyan,
    secondary = SoftPeriwinkle,
    onSecondary = Color(0xFF0D1026),
    secondaryContainer = Color(0xFF1E223D),
    onSecondaryContainer = SoftPeriwinkle,
    background = ObsidianBackground,
    onBackground = ObsidianTextPrimary,
    surface = ObsidianSurface,
    onSurface = ObsidianTextPrimary,
    surfaceVariant = Color(0xFF171E2C),
    onSurfaceVariant = ObsidianTextSecondary,
    outline = Color(0xFF2B3548),
    error = CoralError,
    onError = Color(0xFF280808),
  )

private val LuminaLightColorScheme =
  lightColorScheme(
    primary = DeepCyan,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6EFFF),
    onPrimaryContainer = Color(0xFF082C42),
    secondary = DeepIndigo,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0E4FF),
    onSecondaryContainer = Color(0xFF1A1B4B),
    background = MistBackground,
    onBackground = MistTextPrimary,
    surface = MistSurface,
    onSurface = MistTextPrimary,
    surfaceVariant = Color(0xFFE2E8F0),
    onSurfaceVariant = MistTextSecondary,
    outline = Color(0xFFCBD5E1),
    error = Color(0xFFDC2626),
    onError = Color.White,
  )

@Composable
fun LuminaTheme(
  themeMode: ThemeMode = ThemeMode.DARK,
  content: @Composable () -> Unit,
) {
  val useDark =
    when (themeMode) {
      ThemeMode.DARK -> true
      ThemeMode.LIGHT -> false
      ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

  val colorScheme = if (useDark) LuminaDarkColorScheme else LuminaLightColorScheme
  val glassTokens =
    if (useDark) {
      GlassTokens(
        isDark = true,
        backdrop = ObsidianBackground,
        glassSurface = ObsidianGlass,
        glassElevated = ObsidianGlassElevated,
        borderTop = ObsidianBorderTop,
        borderBottom = ObsidianBorderBottom,
        navPill = Color(0x2E7DD3FC),
        scrimGradientEnd = Color(0xD9070A10),
      )
    } else {
      GlassTokens(
        isDark = false,
        backdrop = MistBackground,
        glassSurface = MistGlass,
        glassElevated = MistGlassElevated,
        borderTop = MistBorderTop,
        borderBottom = MistBorderBottom,
        navPill = Color(0x260284C7),
        scrimGradientEnd = Color(0xB30F172A),
      )
    }

  CompositionLocalProvider(LocalGlassTokens provides glassTokens) {
    MaterialTheme(colorScheme = colorScheme, typography = LuminaTypography, content = content)
  }
}
