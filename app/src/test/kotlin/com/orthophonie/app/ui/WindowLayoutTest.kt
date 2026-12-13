package com.orthophonie.app.ui

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Test

class WindowLayoutTest {
  @Test
  fun layoutTypeForWidth_mapsPhoneAndTabletBreakpoints() {
    assertEquals(ScreenLayoutType.COMPACT, layoutTypeForWidth(360.dp))
    assertEquals(ScreenLayoutType.COMPACT, layoutTypeForWidth(599.dp))
    assertEquals(ScreenLayoutType.MEDIUM, layoutTypeForWidth(600.dp))
    assertEquals(ScreenLayoutType.MEDIUM, layoutTypeForWidth(839.dp))
    assertEquals(ScreenLayoutType.EXPANDED, layoutTypeForWidth(840.dp))
    assertEquals(ScreenLayoutType.EXPANDED, layoutTypeForWidth(1280.dp))
  }
}
