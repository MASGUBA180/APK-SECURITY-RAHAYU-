package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// ============================================================================
// NAMA FILE : Theme.kt
// FUNGSI    : Wrapper Material 3 Theme untuk Jadwalku Security dengan skema
//             warna taktis konsisten, bentuk sudut rapi, dan tipografi lokal.
// ============================================================================

private val JadwalkuLightColors = lightColorScheme(
  primary = NavyPrimary,
  onPrimary = Color.White,
  primaryContainer = Color(0xFFD6E4F0),
  onPrimaryContainer = NavyDark,
  secondary = BrassAccent,
  onSecondary = BrassOnAccent,
  secondaryContainer = BrassSoft,
  onSecondaryContainer = Color(0xFF4F3400),
  tertiary = ShiftPagiDepanAccent,
  onTertiary = Color.White,
  tertiaryContainer = ShiftPagiDepanBg,
  onTertiaryContainer = ShiftPagiDepanFg,
  background = LightBackground,
  onBackground = LightOnBackground,
  surface = LightSurface,
  onSurface = LightOnBackground,
  surfaceVariant = LightSurfaceVariant,
  onSurfaceVariant = LightOnSurfaceVariant,
  outline = LightOutline,
  outlineVariant = Color(0xFFE3EAF1),
  error = ShiftOverrideAccent,
  onError = Color.White,
  errorContainer = ShiftOverrideBg,
  onErrorContainer = ShiftOverrideFg,
)

private val JadwalkuDarkColors = darkColorScheme(
  primary = Color(0xFF9AC6F0),
  onPrimary = NavyDark,
  primaryContainer = Color(0xFF1A3C5E),
  onPrimaryContainer = Color(0xFFD6E8FA),
  secondary = Color(0xFFF0BE59),
  onSecondary = Color(0xFF3A2600),
  secondaryContainer = Color(0xFF533904),
  onSecondaryContainer = Color(0xFFFFE7B0),
  tertiary = Color(0xFF5DD4B7),
  onTertiary = Color(0xFF00382C),
  tertiaryContainer = Color(0xFF0C4A3C),
  onTertiaryContainer = Color(0xFFCBF5EA),
  background = DarkBackground,
  onBackground = DarkOnBackground,
  surface = DarkSurface,
  onSurface = DarkOnBackground,
  surfaceVariant = DarkSurfaceVariant,
  onSurfaceVariant = DarkOnSurfaceVariant,
  outline = DarkOutline,
  outlineVariant = Color(0xFF223347),
  error = Color(0xFFFF8A80),
  onError = Color(0xFF4A0C08),
  errorContainer = Color(0xFF6B1812),
  onErrorContainer = Color(0xFFFFDAD6),
)

val JadwalkuShapes = Shapes(
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(22.dp),
)

@Composable
fun JadwalkuSecurityTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) JadwalkuDarkColors else JadwalkuLightColors
  MaterialTheme(
    colorScheme = colorScheme,
    typography = AppTypography,
    shapes = JadwalkuShapes,
    content = content,
  )
}
