package com.orthophonie.app.ui.theme

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.orthophonie.app.ui.ScreenLayoutType
import io.kotest.matchers.comparables.shouldBeGreaterThanOrEqualTo
import io.kotest.matchers.comparables.shouldBeLessThan
import org.junit.Test

class AppSpacingTest {
  @Test
  fun `Given wider layouts, When spacing is computed, Then horizontal screen margins grow`() {
    // Arrange
    val layoutTypes: List<ScreenLayoutType> = ScreenLayoutType.entries

    // Act
    val (compact: AppSpacing, medium: AppSpacing, expanded: AppSpacing) = layoutTypes.map(::appSpacingFor)

    // Assert
    compact.screenHorizontal shouldBeLessThan medium.screenHorizontal
    medium.screenHorizontal shouldBeLessThan expanded.screenHorizontal
  }

  @Test
  fun `Given wider layouts, When spacing is computed, Then vertical screen margins grow`() {
    // Arrange
    val layoutTypes: List<ScreenLayoutType> = ScreenLayoutType.entries

    // Act
    val (compact: AppSpacing, medium: AppSpacing, expanded: AppSpacing) = layoutTypes.map(::appSpacingFor)

    // Assert
    compact.screenVertical shouldBeLessThan medium.screenVertical
    medium.screenVertical shouldBeLessThan expanded.screenVertical
  }

  @Test
  fun `Given any layout, When spacing is computed, Then touch targets are at least 48dp`() {
    // Arrange
    val layoutTypes: List<ScreenLayoutType> = ScreenLayoutType.entries

    // Act
    val touchTargets: List<Dp> = layoutTypes.map { appSpacingFor(it).minTouchTarget }

    // Assert
    touchTargets.forEach { it shouldBeGreaterThanOrEqualTo 48.dp }
  }
}
