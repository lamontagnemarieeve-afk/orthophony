package com.orthophonie.app.ui.theme

import androidx.compose.ui.unit.dp
import com.orthophonie.app.ui.ScreenLayoutType
import org.junit.Assert.assertTrue
import org.junit.Test

class AppSpacingTest {
  @Test
  fun appSpacingFor_scalesMarginsMonotonicallyAndEnforcesTouchTarget() {
    val compact = appSpacingFor(ScreenLayoutType.COMPACT)
    val medium = appSpacingFor(ScreenLayoutType.MEDIUM)
    val expanded = appSpacingFor(ScreenLayoutType.EXPANDED)

    assertTrue(compact.screenHorizontal < medium.screenHorizontal)
    assertTrue(medium.screenHorizontal < expanded.screenHorizontal)

    assertTrue(compact.screenVertical < medium.screenVertical)
    assertTrue(medium.screenVertical < expanded.screenVertical)

    assertTrue(compact.minTouchTarget >= 48.dp)
    assertTrue(medium.minTouchTarget >= 48.dp)
    assertTrue(expanded.minTouchTarget >= 48.dp)
  }
}
