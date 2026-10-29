package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
  primary = KupaGreenSecondary,
  onPrimary = Color.White,
  primaryContainer = KupaGreenDark,
  onPrimaryContainer = Color.White,
  secondary = KupaOrangeAccent,
  onSecondary = Color.White,
  background = BackgroundDark,
  surface = SurfaceDark,
  onBackground = TextPrimaryDark,
  onSurface = TextPrimaryDark,
  surfaceVariant = Color(0xFF374151),
  onSurfaceVariant = TextSecondaryDark,
  outline = Color(0xFF4B5563)
)

private val LightColorScheme = lightColorScheme(
  primary = KupaGreenPrimary,
  onPrimary = Color.White,
  primaryContainer = KupaGreenLight,
  onPrimaryContainer = KupaGreenDark,
  secondary = KupaOrangeAccent,
  onSecondary = Color.White,
  background = BackgroundLight,
  surface = SurfaceLight,
  onBackground = TextPrimary,
  onSurface = TextPrimary,
  surfaceVariant = Color(0xFFF3F4F6),
  onSurfaceVariant = TextSecondary,
  outline = BorderLight
)

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  dynamicColor: Boolean = false, // Set to false to preserve Kupa's iconic emerald branding
  content: @Composable () -> Unit
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    content = content
  )
}
