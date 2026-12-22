package com.orthophonie.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.orthophonie.app.ui.ScreenLayoutType

/**
 * Typed spacing and layout tokens provided through [AppTheme.spacing] so every screen uses
 * a coherent 4dp grid and adaptive margins without legacy XML dimension files.
 */
@Immutable
data class AppSpacing(
  val none: Dp = 0.dp,
  val xxs: Dp = 4.dp,
  val xs: Dp = 8.dp,
  val sm: Dp = 12.dp,
  val md: Dp = 16.dp,
  val lg: Dp = 24.dp,
  val xl: Dp = 32.dp,
  val xxl: Dp = 48.dp,
  val screenHorizontal: Dp = 16.dp,
  val screenVertical: Dp = 20.dp,
  val sectionGap: Dp = 20.dp,
  val itemGap: Dp = 12.dp,
  val cardPadding: Dp = 20.dp,
  val minTouchTarget: Dp = 48.dp,
  val maxContentWidth: Dp = 960.dp,
)

/**
 * Computes coherent, breakpoint-aware spacing tokens for the current [ScreenLayoutType].
 */
fun appSpacingFor(layoutType: ScreenLayoutType): AppSpacing =
  when (layoutType) {
    ScreenLayoutType.COMPACT -> {
      AppSpacing(
        screenHorizontal = 16.dp,
        screenVertical = 20.dp,
        sectionGap = 20.dp,
        itemGap = 12.dp,
        cardPadding = 20.dp,
      )
    }

    ScreenLayoutType.MEDIUM -> {
      AppSpacing(
        screenHorizontal = 32.dp,
        screenVertical = 28.dp,
        sectionGap = 24.dp,
        itemGap = 16.dp,
        cardPadding = 24.dp,
      )
    }

    ScreenLayoutType.EXPANDED -> {
      AppSpacing(
        screenHorizontal = 48.dp,
        screenVertical = 36.dp,
        sectionGap = 32.dp,
        itemGap = 20.dp,
        cardPadding = 28.dp,
      )
    }
  }

val LocalAppSpacing = staticCompositionLocalOf { AppSpacing() }
