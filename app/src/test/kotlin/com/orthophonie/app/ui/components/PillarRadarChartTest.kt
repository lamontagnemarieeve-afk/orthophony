package com.orthophonie.app.ui.components

import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.math.PI

class PillarRadarChartTest {
  @Test
  fun radarAxisAngleRadians_startsAtTopAndAdvancesClockwise() {
    assertEquals(-PI / 2.0, radarAxisAngleRadians(index = 0, axisCount = 6), EPSILON)
    assertEquals(-PI / 6.0, radarAxisAngleRadians(index = 1, axisCount = 6), EPSILON)
    assertEquals(PI / 6.0, radarAxisAngleRadians(index = 2, axisCount = 6), EPSILON)
    assertEquals(PI / 2.0, radarAxisAngleRadians(index = 3, axisCount = 6), EPSILON)
  }

  @Test
  fun radarPointForValue_clampsFractionToUnitInterval() {
    val center = RadarPoint(x = 100f, y = 100f)
    val topAngle = radarAxisAngleRadians(index = 0, axisCount = 6)

    val belowZero = radarPointForValue(center = center, maxRadius = 50f, fraction = -0.4f, angleRadians = topAngle)
    assertEquals(100f, belowZero.x, FLOAT_EPSILON)
    assertEquals(100f, belowZero.y, FLOAT_EPSILON)

    val aboveOne = radarPointForValue(center = center, maxRadius = 50f, fraction = 1.8f, angleRadians = topAngle)
    assertEquals(100f, aboveOne.x, FLOAT_EPSILON)
    assertEquals(50f, aboveOne.y, FLOAT_EPSILON)
  }

  @Test
  fun radarPolygonPoints_mapsSixAxesAroundCenter() {
    val center = RadarPoint(x = 0f, y = 0f)
    val points = radarPolygonPoints(center = center, maxRadius = 100f, fractions = listOf(1f, 0f, 0f, 0.5f, 0f, 0f))

    assertEquals(6, points.size)
    assertEquals(0f, points[0].x, FLOAT_EPSILON)
    assertEquals(-100f, points[0].y, FLOAT_EPSILON)
    assertEquals(0f, points[1].x, FLOAT_EPSILON)
    assertEquals(0f, points[1].y, FLOAT_EPSILON)
    assertEquals(0f, points[3].x, FLOAT_EPSILON)
    assertEquals(50f, points[3].y, FLOAT_EPSILON)
  }

  private companion object {
    const val EPSILON = 1e-6
    const val FLOAT_EPSILON = 1e-3f
  }
}
