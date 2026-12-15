package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val DarkStudioColorScheme =
  darkColorScheme(
    primary = NeonCoral,
    onPrimary = Color.White,
    primaryContainer = NeonCoralContainer,
    onPrimaryContainer = OnNeonCoralContainer,
    secondary = CyberCyan,
    onSecondary = Color(0xFF002026),
    secondaryContainer = CyberCyanContainer,
    onSecondaryContainer = OnCyberCyanContainer,
    tertiary = ViralGold,
    onTertiary = Color(0xFF281B00),
    tertiaryContainer = ViralGoldContainer,
    onTertiaryContainer = OnViralGoldContainer,
    background = ObsidianBg,
    onBackground = StudioTextPrimary,
    surface = ObsidianSurface,
    onSurface = StudioTextPrimary,
    surfaceVariant = ObsidianSurfaceHigh,
    onSurfaceVariant = StudioTextMuted,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = ObsidianSurfaceLow,
    surfaceContainer = ObsidianSurface,
    surfaceContainerHigh = ObsidianSurfaceHigh,
    surfaceContainerHighest = ObsidianSurfaceHighest,
    outline = StudioOutline,
    outlineVariant = StudioOutlineSubtle,
    error = StudioError,
    onError = Color.White,
    errorContainer = StudioErrorContainer,
    onErrorContainer = OnStudioErrorContainer,
  )

private val LightStudioColorScheme =
  lightColorScheme(
    primary = LightCoral,
    onPrimary = Color.White,
    primaryContainer = LightCoralContainer,
    onPrimaryContainer = Color(0xFF3E0014),
    secondary = LightCyan,
    onSecondary = Color.White,
    secondaryContainer = LightCyanContainer,
    onSecondaryContainer = Color(0xFF001F25),
    tertiary = LightGold,
    onTertiary = Color.White,
    tertiaryContainer = LightGoldContainer,
    onTertiaryContainer = Color(0xFF2A1900),
    background = LightBg,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceHigh,
    onSurfaceVariant = LightTextMuted,
    surfaceContainerLow = LightBg,
    surfaceContainer = LightSurface,
    surfaceContainerHigh = LightSurfaceHigh,
    outline = LightOutline,
    outlineVariant = Color(0xFFE6E4F0),
    error = Color(0xFFBA1A3A),
    onError = Color.White,
  )

val HookFypShapes =
  Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

@Composable
fun HookFypTheme(
  // Obsidian Studio dark theme is the signature aesthetic for TikTok creators
  darkTheme: Boolean = true,
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkStudioColorScheme else LightStudioColorScheme
  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    shapes = HookFypShapes,
    content = content,
  )
}
