package com.orthophonie.app.ui

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.kotest.matchers.shouldBe
import org.junit.Test

class WindowLayoutTest {
  @Test
  fun `Given widths below 600dp, When the layout is chosen, Then it is compact`() {
    // Arrange
    val phoneWidths: List<Dp> = listOf(360.dp, 599.dp)

    // Act
    val layoutsByWidth: Map<Dp, ScreenLayoutType> = phoneWidths.associateWith(::layoutTypeForWidth)

    // Assert
    layoutsByWidth shouldBe mapOf(360.dp to ScreenLayoutType.COMPACT, 599.dp to ScreenLayoutType.COMPACT)
  }

  @Test
  fun `Given widths from 600dp to below 840dp, When the layout is chosen, Then it is medium`() {
    // Arrange
    val smallTabletWidths: List<Dp> = listOf(600.dp, 839.dp)

    // Act
    val layoutsByWidth: Map<Dp, ScreenLayoutType> = smallTabletWidths.associateWith(::layoutTypeForWidth)

    // Assert
    layoutsByWidth shouldBe mapOf(600.dp to ScreenLayoutType.MEDIUM, 839.dp to ScreenLayoutType.MEDIUM)
  }

  @Test
  fun `Given widths of 840dp and above, When the layout is chosen, Then it is expanded`() {
    // Arrange
    val largeTabletWidths: List<Dp> = listOf(840.dp, 1280.dp)

    // Act
    val layoutsByWidth: Map<Dp, ScreenLayoutType> = largeTabletWidths.associateWith(::layoutTypeForWidth)

    // Assert
    layoutsByWidth shouldBe mapOf(840.dp to ScreenLayoutType.EXPANDED, 1280.dp to ScreenLayoutType.EXPANDED)
  }
}
