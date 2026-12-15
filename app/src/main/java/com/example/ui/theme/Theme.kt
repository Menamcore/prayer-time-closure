package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.model.AppLanguage
import com.example.model.ArabicStrings
import com.example.model.EnglishStrings
import com.example.model.LocalStrings
import com.example.model.ThemeMode

@Immutable
data class StatusColors(
  val openContent: Color,
  val openContainer: Color,
  val warningContent: Color,
  val warningContainer: Color,
  val closedContent: Color,
  val closedContainer: Color,
  val heroStart: Color,
  val heroEnd: Color,
)

val LocalStatusColors =
  staticCompositionLocalOf {
    StatusColors(
      openContent = OpenTextLight,
      openContainer = OpenContainerLight,
      warningContent = WarningTextLight,
      warningContainer = WarningContainerLight,
      closedContent = ClosedTextLight,
      closedContainer = ClosedContainerLight,
      heroStart = Color(0xFF0E4733),
      heroEnd = Color(0xFF1A6B4E),
    )
  }

private val LightColorScheme =
  lightColorScheme(
    primary = MedinaEmeraldPrimary,
    onPrimary = MedinaOnPrimary,
    primaryContainer = MedinaPrimaryContainer,
    onPrimaryContainer = MedinaOnPrimaryContainer,
    secondary = BrassSecondary,
    onSecondary = BrassOnSecondary,
    secondaryContainer = BrassSecondaryContainer,
    onSecondaryContainer = BrassOnSecondaryContainer,
    tertiary = SlateTealTertiary,
    tertiaryContainer = SlateTealContainer,
    background = OasisBackgroundLight,
    onBackground = InkTextLight,
    surface = OasisSurfaceLight,
    onSurface = InkTextLight,
    surfaceVariant = OasisSurfaceVariantLight,
    onSurfaceVariant = MutedTextLight,
    outline = OasisOutlineLight,
    outlineVariant = OasisOutlineLight.copy(alpha = 0.6f),
  )

private val DarkColorScheme =
  darkColorScheme(
    primary = MintEmeraldPrimaryDark,
    onPrimary = MintOnPrimaryDark,
    primaryContainer = MintPrimaryContainerDark,
    onPrimaryContainer = MintOnPrimaryContainerDark,
    secondary = SandGoldSecondaryDark,
    onSecondary = SandOnSecondaryDark,
    secondaryContainer = SandSecondaryContainerDark,
    onSecondaryContainer = SandOnSecondaryContainerDark,
    background = OasisBackgroundDark,
    onBackground = InkTextDark,
    surface = OasisSurfaceDark,
    onSurface = InkTextDark,
    surfaceVariant = OasisSurfaceVariantDark,
    onSurfaceVariant = MutedTextDark,
    outline = OasisOutlineDark,
    outlineVariant = OasisOutlineDark.copy(alpha = 0.65f),
  )

private val AppShapes =
  Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

@Composable
fun PrayerWindowsTheme(
  themeMode: ThemeMode = ThemeMode.SYSTEM,
  language: AppLanguage = AppLanguage.EN,
  content: @Composable () -> Unit,
) {
  val isDark =
    when (themeMode) {
      ThemeMode.SYSTEM -> isSystemInDarkTheme()
      ThemeMode.LIGHT -> false
      ThemeMode.DARK -> true
    }

  val isArabic = language == AppLanguage.AR
  val colorScheme = if (isDark) DarkColorScheme else LightColorScheme
  val statusColors =
    if (isDark) {
      StatusColors(
        openContent = OpenTextDark,
        openContainer = OpenContainerDark,
        warningContent = WarningTextDark,
        warningContainer = WarningContainerDark,
        closedContent = ClosedTextDark,
        closedContainer = ClosedContainerDark,
        heroStart = Color(0xFF092B1F),
        heroEnd = Color(0xFF144B37),
      )
    } else {
      StatusColors(
        openContent = OpenTextLight,
        openContainer = OpenContainerLight,
        warningContent = WarningTextLight,
        warningContainer = WarningContainerLight,
        closedContent = ClosedTextLight,
        closedContainer = ClosedContainerLight,
        heroStart = Color(0xFF0E4733),
        heroEnd = Color(0xFF1B6E50),
      )
    }

  val strings = if (isArabic) ArabicStrings else EnglishStrings
  val layoutDirection = if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr

  CompositionLocalProvider(
    LocalStatusColors provides statusColors,
    LocalStrings provides strings,
    LocalLayoutDirection provides layoutDirection,
  ) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = buildAppTypography(isArabic),
      shapes = AppShapes,
      content = content,
    )
  }
}
