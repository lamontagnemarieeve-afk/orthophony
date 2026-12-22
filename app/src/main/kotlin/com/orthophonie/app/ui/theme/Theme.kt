package com.orthophonie.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalContext
import com.orthophonie.app.ui.LocalScreenLayoutType
import com.orthophonie.app.ui.ScreenLayoutType

private val DarkColorScheme =
  darkColorScheme(
    primary = BrandColors.primaryDark,
    onPrimary = BrandColors.onPrimaryDark,
    primaryContainer = BrandColors.primaryContainerDark,
    onPrimaryContainer = BrandColors.onPrimaryContainerDark,
    secondary = BrandColors.secondaryDark,
    onSecondary = BrandColors.onSecondaryDark,
    secondaryContainer = BrandColors.secondaryContainerDark,
    onSecondaryContainer = BrandColors.onSecondaryContainerDark,
    tertiary = BrandColors.tertiaryDark,
    onTertiary = BrandColors.onTertiaryDark,
    tertiaryContainer = BrandColors.tertiaryContainerDark,
    onTertiaryContainer = BrandColors.onTertiaryContainerDark,
    error = BrandColors.errorDark,
    onError = BrandColors.onErrorDark,
    errorContainer = BrandColors.errorContainerDark,
    onErrorContainer = BrandColors.onErrorContainerDark,
    background = BrandColors.backgroundDark,
    onBackground = BrandColors.onBackgroundDark,
    surface = BrandColors.surfaceDark,
    onSurface = BrandColors.onSurfaceDark,
    surfaceVariant = BrandColors.surfaceVariantDark,
    onSurfaceVariant = BrandColors.onSurfaceVariantDark,
    surfaceContainerLowest = BrandColors.surfaceContainerLowestDark,
    surfaceContainerLow = BrandColors.surfaceContainerLowDark,
    surfaceContainer = BrandColors.surfaceContainerDark,
    surfaceContainerHigh = BrandColors.surfaceContainerHighDark,
    surfaceContainerHighest = BrandColors.surfaceContainerHighestDark,
    outline = BrandColors.outlineDark,
    outlineVariant = BrandColors.outlineVariantDark,
  )

private val LightColorScheme =
  lightColorScheme(
    primary = BrandColors.primaryLight,
    onPrimary = BrandColors.onPrimaryLight,
    primaryContainer = BrandColors.primaryContainerLight,
    onPrimaryContainer = BrandColors.onPrimaryContainerLight,
    secondary = BrandColors.secondaryLight,
    onSecondary = BrandColors.onSecondaryLight,
    secondaryContainer = BrandColors.secondaryContainerLight,
    onSecondaryContainer = BrandColors.onSecondaryContainerLight,
    tertiary = BrandColors.tertiaryLight,
    onTertiary = BrandColors.onTertiaryLight,
    tertiaryContainer = BrandColors.tertiaryContainerLight,
    onTertiaryContainer = BrandColors.onTertiaryContainerLight,
    error = BrandColors.errorLight,
    onError = BrandColors.onErrorLight,
    errorContainer = BrandColors.errorContainerLight,
    onErrorContainer = BrandColors.onErrorContainerLight,
    background = BrandColors.backgroundLight,
    onBackground = BrandColors.onBackgroundLight,
    surface = BrandColors.surfaceLight,
    onSurface = BrandColors.onSurfaceLight,
    surfaceVariant = BrandColors.surfaceVariantLight,
    onSurfaceVariant = BrandColors.onSurfaceVariantLight,
    surfaceContainerLowest = BrandColors.surfaceContainerLowestLight,
    surfaceContainerLow = BrandColors.surfaceContainerLowLight,
    surfaceContainer = BrandColors.surfaceContainerLight,
    surfaceContainerHigh = BrandColors.surfaceContainerHighLight,
    surfaceContainerHighest = BrandColors.surfaceContainerHighestLight,
    outline = BrandColors.outlineLight,
    outlineVariant = BrandColors.outlineVariantLight,
  )

/**
 * Convenience accessor for custom design-system tokens provided by [AppTheme].
 */
object AppTheme {
  val spacing: AppSpacing
    @Composable
    @ReadOnlyComposable
    get() = LocalAppSpacing.current

  val layoutType: ScreenLayoutType
    @Composable
    @ReadOnlyComposable
    get() = LocalScreenLayoutType.current
}

/**
 * Generic app theme wrapper providing Material 3 colors, typography, shapes, and adaptive spacing.
 */
@Composable
fun AppTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  dynamicColor: Boolean = false,
  layoutType: ScreenLayoutType = ScreenLayoutType.COMPACT,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }

      darkTheme -> {
        DarkColorScheme
      }

      else -> {
        LightColorScheme
      }
    }

  val spacing = appSpacingFor(layoutType)

  CompositionLocalProvider(
    LocalAppSpacing provides spacing,
    LocalScreenLayoutType provides layoutType,
  ) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = AppTypography,
      shapes = AppShapes,
      content = content,
    )
  }
}
