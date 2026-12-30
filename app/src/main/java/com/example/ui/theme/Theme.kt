package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
  primary = EmeraldPrimary,
  onPrimary = EmeraldOnPrimary,
  primaryContainer = EmeraldContainer,
  onPrimaryContainer = OnEmeraldContainer,
  secondary = GoldSecondary,
  onSecondary = GoldOnSecondary,
  secondaryContainer = GoldContainer,
  onSecondaryContainer = OnGoldContainer,
  tertiary = TealTertiary,
  onTertiary = Color.White,
  tertiaryContainer = TealContainer,
  onTertiaryContainer = OnTealContainer,
  background = ParchmentBackground,
  onBackground = InkOnSurface,
  surface = ParchmentSurface,
  onSurface = InkOnSurface,
  surfaceVariant = SurfaceVariantCream,
  onSurfaceVariant = InkMuted,
  surfaceContainerLowest = Color.White,
  surfaceContainerLow = WarmCardSurface,
  surfaceContainer = WarmCardSurface,
  surfaceContainerHigh = SurfaceVariantCream,
  surfaceContainerHighest = OutlineSubtle,
  outline = OutlineSand,
  outlineVariant = OutlineSubtle,
  error = ErrorCoral,
  onError = Color.White,
  errorContainer = ErrorContainerSoft,
  onErrorContainer = OnErrorContainerSoft,
)

private val DarkColorScheme = darkColorScheme(
  primary = DarkEmeraldPrimary,
  onPrimary = DarkOnEmeraldPrimary,
  primaryContainer = DarkEmeraldContainer,
  onPrimaryContainer = DarkOnEmeraldContainer,
  secondary = DarkGoldSecondary,
  onSecondary = DarkOnGoldSecondary,
  secondaryContainer = DarkGoldContainer,
  onSecondaryContainer = DarkOnGoldContainer,
  tertiary = DarkTealTertiary,
  onTertiary = Color(0xFF003635),
  tertiaryContainer = DarkTealContainer,
  onTertiaryContainer = DarkOnTealContainer,
  background = DarkBackground,
  onBackground = DarkOnSurface,
  surface = DarkSurface,
  onSurface = DarkOnSurface,
  surfaceVariant = DarkSurfaceVariant,
  onSurfaceVariant = DarkMutedText,
  surfaceContainerLowest = Color(0xFF08120F),
  surfaceContainerLow = DarkCardSurface,
  surfaceContainer = DarkCardSurface,
  surfaceContainerHigh = DarkSurfaceVariant,
  surfaceContainerHighest = DarkOutlineSubtle,
  outline = DarkOutline,
  outlineVariant = DarkOutlineSubtle,
  error = DarkErrorCoral,
  onError = Color(0xFF690005),
  errorContainer = DarkErrorContainer,
  onErrorContainer = DarkOnErrorContainer,
)

@Immutable
data class SemanticColors(
  val success: Color,
  val successContainer: Color,
  val onSuccessContainer: Color,
  val goldAccent: Color,
)

val LocalSemanticColors = staticCompositionLocalOf {
  SemanticColors(
    success = SuccessGreen,
    successContainer = SuccessContainerSoft,
    onSuccessContainer = OnSuccessContainerSoft,
    goldAccent = GoldAccent,
  )
}

private val AppShapes = Shapes(
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(22.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun QuranShikhiTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  val semanticColors = if (darkTheme) {
    SemanticColors(
      success = DarkSuccessGreen,
      successContainer = DarkSuccessContainer,
      onSuccessContainer = DarkOnSuccessContainer,
      goldAccent = DarkGoldSecondary,
    )
  } else {
    SemanticColors(
      success = SuccessGreen,
      successContainer = SuccessContainerSoft,
      onSuccessContainer = OnSuccessContainerSoft,
      goldAccent = GoldAccent,
    )
  }

  androidx.compose.runtime.CompositionLocalProvider(
    LocalSemanticColors provides semanticColors
  ) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = QuranTypography,
      shapes = AppShapes,
      content = content,
    )
  }
}
