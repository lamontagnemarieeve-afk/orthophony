package com.orthophonie.app.ui

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Window width breakpoints aligned with Material 3 adaptive layout guidance.
 */
enum class ScreenLayoutType {
  COMPACT,
  MEDIUM,
  EXPANDED,
}

private val MediumBreakpoint = 600.dp
private val ExpandedBreakpoint = 840.dp

/**
 * Maps the available viewport width to a [ScreenLayoutType].
 */
fun layoutTypeForWidth(width: Dp): ScreenLayoutType =
  when {
    width < MediumBreakpoint -> ScreenLayoutType.COMPACT
    width < ExpandedBreakpoint -> ScreenLayoutType.MEDIUM
    else -> ScreenLayoutType.EXPANDED
  }

val LocalScreenLayoutType = staticCompositionLocalOf { ScreenLayoutType.COMPACT }
