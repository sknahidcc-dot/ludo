package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.domain.ludo.PlayerColor

private val DarkColorScheme = darkColorScheme(
  primary = Color(0xFF7FA6FF),
  onPrimary = Color(0xFF0A1B42),
  primaryContainer = Color(0xFF1F3466),
  onPrimaryContainer = Color(0xFFDCE6FF),
  secondary = Color(0xFF56D49B),
  onSecondary = Color(0xFF052E1D),
  secondaryContainer = Color(0xFF134730),
  onSecondaryContainer = Color(0xFFCFF7E2),
  background = StudioNightBg,
  onBackground = StudioNightInk,
  surface = StudioNightSurface,
  onSurface = StudioNightInk,
  surfaceVariant = StudioNightSurfaceHigh,
  onSurfaceVariant = StudioNightInkMuted,
  outline = StudioNightBorder,
)

private val LightColorScheme = lightColorScheme(
  primary = StudioIndigo,
  onPrimary = Color.White,
  primaryContainer = Color(0xFFE3EAFC),
  onPrimaryContainer = Color(0xFF11214F),
  secondary = StudioEmeraldAccent,
  onSecondary = Color.White,
  secondaryContainer = Color(0xFFD7F4E6),
  onSecondaryContainer = Color(0xFF0A3D27),
  background = StudioAlabaster,
  onBackground = StudioInk,
  surface = StudioSurface,
  onSurface = StudioInk,
  surfaceVariant = StudioSurfaceWarm,
  onSurfaceVariant = StudioInkMuted,
  outline = StudioBorder,
)

data class PlayerPalette(
  val main: Color,
  val dark: Color,
  val tint: Color,
  val onMain: Color,
)

fun PlayerColor.palette(): PlayerPalette = when (this) {
  PlayerColor.RED -> PlayerPalette(LudoRed, LudoRedDark, LudoRedTint, Color.White)
  PlayerColor.GREEN -> PlayerPalette(LudoGreen, LudoGreenDark, LudoGreenTint, Color.White)
  PlayerColor.YELLOW -> PlayerPalette(LudoYellow, LudoYellowDark, LudoYellowTint, Color(0xFF2B1C00))
  PlayerColor.BLUE -> PlayerPalette(LudoBlue, LudoBlueDark, LudoBlueTint, Color.White)
}

@Composable
fun PureLudoTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    content = content,
  )
}
