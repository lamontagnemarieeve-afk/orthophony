package com.orthophonie.app.ui.components

import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.doubles.plusOrMinus
import io.kotest.matchers.floats.plusOrMinus
import io.kotest.matchers.shouldBe
import org.junit.Test
import kotlin.math.PI

class PillarRadarChartTest {
  @Test
  fun `Given six axes, When the first axis is placed, Then it points to the top`() {
    // Arrange
    val axisCount: Int = 6

    // Act
    val firstAngle: Double = radarAxisAngleRadians(index = 0, axisCount = axisCount)

    // Assert
    firstAngle shouldBe (-PI / 2.0 plusOrMinus EPSILON)
  }

  @Test
  fun `Given six axes, When the following axes are placed, Then they advance clockwise`() {
    // Arrange
    val axisCount: Int = 6

    // Act
    val angles: List<Double> = (1..3).map { radarAxisAngleRadians(index = it, axisCount = axisCount) }

    // Assert
    angles shouldHaveSize 3
    angles[0] shouldBe (-PI / 6.0 plusOrMinus EPSILON)
    angles[1] shouldBe (PI / 6.0 plusOrMinus EPSILON)
    angles[2] shouldBe (PI / 2.0 plusOrMinus EPSILON)
  }

  @Test
  fun `Given a score below zero, When it is plotted, Then it stays at the center`() {
    // Arrange
    val center: RadarPoint = RadarPoint(x = 100f, y = 100f)
    val topAngle: Double = radarAxisAngleRadians(index = 0, axisCount = 6)

    // Act
    val point: RadarPoint =
      radarPointForValue(center = center, maxRadius = 50f, fraction = -0.4f, angleRadians = topAngle)

    // Assert
    point.x shouldBe (100f plusOrMinus FLOAT_EPSILON)
    point.y shouldBe (100f plusOrMinus FLOAT_EPSILON)
  }

  @Test
  fun `Given a score above one, When it is plotted, Then it stops at the outer radius`() {
    // Arrange
    val center: RadarPoint = RadarPoint(x = 100f, y = 100f)
    val topAngle: Double = radarAxisAngleRadians(index = 0, axisCount = 6)

    // Act
    val point: RadarPoint =
      radarPointForValue(center = center, maxRadius = 50f, fraction = 1.8f, angleRadians = topAngle)

    // Assert
    point.x shouldBe (100f plusOrMinus FLOAT_EPSILON)
    point.y shouldBe (50f plusOrMinus FLOAT_EPSILON)
  }

  @Test
  fun `Given six scores, When the polygon is built, Then it has one vertex per axis`() {
    // Arrange
    val scores: List<Float> = someScores()

    // Act
    val vertices: List<RadarPoint> =
      radarPolygonPoints(center = RadarPoint(x = 0f, y = 0f), maxRadius = 100f, fractions = scores)

    // Assert
    vertices shouldHaveSize 6
  }

  @Test
  fun `Given full, empty and half scores, When the polygon is built, Then each vertex sits on its axis`() {
    // Arrange
    val scores: List<Float> = someScores()

    // Act
    val vertices: List<RadarPoint> =
      radarPolygonPoints(center = RadarPoint(x = 0f, y = 0f), maxRadius = 100f, fractions = scores)

    // Assert
    vertices[0].x shouldBe (0f plusOrMinus FLOAT_EPSILON)
    vertices[0].y shouldBe (-100f plusOrMinus FLOAT_EPSILON)
    vertices[1].x shouldBe (0f plusOrMinus FLOAT_EPSILON)
    vertices[1].y shouldBe (0f plusOrMinus FLOAT_EPSILON)
    vertices[3].x shouldBe (0f plusOrMinus FLOAT_EPSILON)
    vertices[3].y shouldBe (50f plusOrMinus FLOAT_EPSILON)
  }

  private fun someScores(): List<Float> = listOf(1f, 0f, 0f, 0.5f, 0f, 0f)

  private companion object {
    const val EPSILON: Double = 1e-6
    const val FLOAT_EPSILON: Float = 1e-3f
  }
}
