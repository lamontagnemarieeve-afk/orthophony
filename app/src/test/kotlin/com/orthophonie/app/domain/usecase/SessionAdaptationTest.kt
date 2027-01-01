package com.orthophonie.app.domain.usecase

import com.orthophonie.app.domain.model.LearningPhase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionAdaptationTest {
  @Test
  fun defaultConstants_matchExpectedPresets() {
    assertEquals(6, DEFAULT_ROUND_COUNT)
    assertEquals(listOf(3, 4, 6), AVAILABLE_ROUND_COUNTS)
    assertEquals(2, DEFAULT_STEP_DOWN_ERROR_THRESHOLD)
  }

  @Test
  fun sessionConfig_usesDefaultsAndAcceptsMinimumBounds() {
    val defaultConfig = SessionConfig()
    assertEquals(DEFAULT_ROUND_COUNT, defaultConfig.roundCount)
    assertEquals(DEFAULT_STEP_DOWN_ERROR_THRESHOLD, defaultConfig.stepDownErrorThreshold)

    val minConfig = SessionConfig(roundCount = 1, stepDownErrorThreshold = 1)
    assertEquals(1, minConfig.roundCount)
    assertEquals(1, minConfig.stepDownErrorThreshold)
  }

  @Test
  fun learningPhasePolicy_showsStarterModelOnArrivalOnlyInAcquisition() {
    assertTrue(LearningPhasePolicy.forPhase(LearningPhase.ACQUISITION).showStarterModelOnArrival)
    assertFalse(LearningPhasePolicy.forPhase(LearningPhase.CONSOLIDATION).showStarterModelOnArrival)
    assertFalse(LearningPhasePolicy.forPhase(LearningPhase.GENERALIZATION).showStarterModelOnArrival)
  }

  @Test
  fun sessionConfig_rejectsInvalidBounds() {
    assertThrows(IllegalArgumentException::class.java) { SessionConfig(roundCount = 0) }
    assertThrows(IllegalArgumentException::class.java) { SessionConfig(roundCount = -3) }
    assertThrows(IllegalArgumentException::class.java) { SessionConfig(stepDownErrorThreshold = 0) }
    assertThrows(IllegalArgumentException::class.java) { SessionConfig(stepDownErrorThreshold = -1) }
  }

  @Test
  fun stepDownState_rejectsInvalidThreshold() {
    assertThrows(IllegalArgumentException::class.java) { StepDownState(errorThreshold = 0) }
    assertThrows(IllegalArgumentException::class.java) { StepDownState(errorThreshold = -2) }
  }

  @Test
  fun scaleStepProgression_rejectsEmptyStepsOrNonPositiveRoundCount() {
    assertThrows(IllegalArgumentException::class.java) {
      scaleStepProgression(emptyList<Int>(), roundCount = 3)
    }
    assertThrows(IllegalArgumentException::class.java) {
      scaleStepProgression(listOf(1, 2, 3), roundCount = 0)
    }
    assertThrows(IllegalArgumentException::class.java) {
      scaleStepProgression(listOf(1, 2, 3), roundCount = -1)
    }
  }

  @Test
  fun scaleStepProgression_scalesGenericSixStepRampAcrossOneToSixRounds() {
    val ramp = listOf("s0", "s1", "s2", "s3", "s4", "s5")

    assertEquals(listOf("s0"), scaleStepProgression(ramp, 1))
    assertEquals(listOf("s0", "s5"), scaleStepProgression(ramp, 2))
    assertEquals(listOf("s0", "s2", "s5"), scaleStepProgression(ramp, 3))
    assertEquals(listOf("s0", "s1", "s3", "s5"), scaleStepProgression(ramp, 4))
    assertEquals(listOf("s0", "s1", "s2", "s3", "s5"), scaleStepProgression(ramp, 5))
    assertEquals(ramp, scaleStepProgression(ramp, 6))
  }

  @Test
  fun stepDownState_activatesAtOrAboveThreshold() {
    val initial = StepDownState()
    assertFalse(initial.isStepDownActive)
    assertEquals(DEFAULT_STEP_DOWN_ERROR_THRESHOLD, initial.errorThreshold)

    assertFalse(initial.onError(roundErrorCount = 0).isStepDownActive)
    assertFalse(initial.onError(roundErrorCount = 1).isStepDownActive)

    val activatedAtThreshold = initial.onError(roundErrorCount = 2)
    assertTrue(activatedAtThreshold.isStepDownActive)
    assertTrue(initial.onError(roundErrorCount = 3).isStepDownActive)
    assertTrue(activatedAtThreshold.onError(roundErrorCount = 1).isStepDownActive)
  }

  @Test
  fun stepDownState_staysActiveWhenAssistedAndClearsOnFirstTrySuccess() {
    val active = StepDownState(isStepDownActive = true)

    val afterAssistedWin = active.onSuccess(firstTry = false)
    assertTrue(afterAssistedWin.isStepDownActive)

    val afterFirstTryWin = afterAssistedWin.onSuccess(firstTry = true)
    assertFalse(afterFirstTryWin.isStepDownActive)

    val inactive = StepDownState(isStepDownActive = false)
    assertFalse(inactive.onSuccess(firstTry = false).isStepDownActive)
    assertFalse(inactive.onSuccess(firstTry = true).isStepDownActive)
  }

  @Test
  fun stepDownState_honorsCustomErrorThreshold() {
    val strict = StepDownState(errorThreshold = 1)
    assertTrue(strict.onError(roundErrorCount = 1).isStepDownActive)

    val lenient = StepDownState(errorThreshold = 3)
    assertFalse(lenient.onError(roundErrorCount = 2).isStepDownActive)
    assertTrue(lenient.onError(roundErrorCount = 3).isStepDownActive)
  }
}
