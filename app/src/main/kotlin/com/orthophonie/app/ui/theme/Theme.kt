package com.orthophonie.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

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
    background = BrandColors.backgroundDark,
    surface = BrandColors.surfaceDark,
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
    background = BrandColors.backgroundLight,
    surface = BrandColors.surfaceLight,
  )

/**
 * Generic app theme wrapper so rebranding only touches [BrandColors] and string/icon resources.
 */
@Composable
fun AppTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }
      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  MaterialTheme(
    colorScheme = colorScheme,
    typography = AppTypography,
    content = content,
  )
}
