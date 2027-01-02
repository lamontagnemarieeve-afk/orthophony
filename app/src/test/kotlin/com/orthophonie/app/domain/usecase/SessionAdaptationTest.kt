package com.orthophonie.app.domain.usecase

import com.orthophonie.app.domain.model.LearningPhase
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import org.junit.Test

class SessionAdaptationTest {
  @Test
  fun `Given the session presets, When they are read, Then lengths are 3, 4 or 6 with 6 by default`() {
    // Arrange, Act
    val defaultRoundCount: Int = DEFAULT_ROUND_COUNT
    val availableRoundCounts: List<Int> = AVAILABLE_ROUND_COUNTS

    // Assert
    defaultRoundCount shouldBe 6
    availableRoundCounts shouldBe listOf(3, 4, 6)
  }

  @Test
  fun `Given the step-down preset, When it is read, Then two errors trigger a step-down`() {
    // Arrange, Act
    val errorThreshold: Int = DEFAULT_STEP_DOWN_ERROR_THRESHOLD

    // Assert
    errorThreshold shouldBe 2
  }

  @Test
  fun `Given no settings, When a session is configured, Then the default presets apply`() {
    // Arrange, Act
    val sessionConfig: SessionConfig = SessionConfig()

    // Assert
    sessionConfig.roundCount shouldBe DEFAULT_ROUND_COUNT
    sessionConfig.stepDownErrorThreshold shouldBe DEFAULT_STEP_DOWN_ERROR_THRESHOLD
  }

  @Test
  fun `Given the smallest allowed values, When a session is configured, Then they are accepted`() {
    // Arrange
    val smallest: Int = 1

    // Act
    val sessionConfig: SessionConfig = SessionConfig(roundCount = smallest, stepDownErrorThreshold = smallest)

    // Assert
    sessionConfig.roundCount shouldBe 1
    sessionConfig.stepDownErrorThreshold shouldBe 1
  }

  @Test
  fun `Given a learning phase, When its policy is read, Then only acquisition shows the model on arrival`() {
    // Arrange
    val expected: Map<LearningPhase, Boolean> =
      mapOf(
        LearningPhase.ACQUISITION to true,
        LearningPhase.CONSOLIDATION to false,
        LearningPhase.GENERALIZATION to false,
      )

    // Act
    val actual: Map<LearningPhase, Boolean> =
      expected.mapValues { LearningPhasePolicy.forPhase(it.key).showStarterModelOnArrival }

    // Assert
    actual shouldBe expected
  }

  @Test
  fun `Given no rounds or a negative count, When a session is configured, Then it is rejected`() {
    // Arrange
    val invalidRoundCounts: List<Int> = listOf(0, -3)

    // Act and Assert
    invalidRoundCounts.forEach { shouldThrow<IllegalArgumentException> { SessionConfig(roundCount = it) } }
  }

  @Test
  fun `Given a zero or negative error threshold, When a session is configured, Then it is rejected`() {
    // Arrange
    val invalidThresholds: List<Int> = listOf(0, -1)

    // Act and Assert
    invalidThresholds.forEach { shouldThrow<IllegalArgumentException> { SessionConfig(stepDownErrorThreshold = it) } }
  }

  @Test
  fun `Given a zero or negative error threshold, When step-down is set up, Then it is rejected`() {
    // Arrange
    val invalidThresholds: List<Int> = listOf(0, -2)

    // Act and Assert
    invalidThresholds.forEach { shouldThrow<IllegalArgumentException> { StepDownState(errorThreshold = it) } }
  }

  @Test
  fun `Given no difficulty steps, When they are spread over rounds, Then it is rejected`() {
    // Arrange
    val noSteps: List<Int> = emptyList()

    // Act and Assert
    shouldThrow<IllegalArgumentException> { scaleStepProgression(noSteps, roundCount = 3) }
  }

  @Test
  fun `Given no rounds or a negative count, When difficulty steps are spread, Then it is rejected`() {
    // Arrange
    val invalidRoundCounts: List<Int> = listOf(0, -1)

    // Act and Assert
    invalidRoundCounts.forEach {
      shouldThrow<IllegalArgumentException> { scaleStepProgression(listOf(1, 2, 3), roundCount = it) }
    }
  }

  @Test
  fun `Given a six-step ramp, When spread over one to six rounds, Then the ramp is kept`() {
    // Arrange
    val ramp: List<String> = listOf("s0", "s1", "s2", "s3", "s4", "s5")
    val expected: List<List<String>> =
      listOf(
        listOf("s0"),
        listOf("s0", "s5"),
        listOf("s0", "s2", "s5"),
        listOf("s0", "s1", "s3", "s5"),
        listOf("s0", "s1", "s2", "s3", "s5"),
        ramp,
      )

    // Act
    val scaled: List<List<String>> = (1..6).map { scaleStepProgression(ramp, it) }

    // Assert
    scaled shouldBe expected
  }

  @Test
  fun `Given a new session, When step-down is read, Then it is off with the default threshold`() {
    // Arrange, Act
    val stepDown: StepDownState = StepDownState()

    // Assert
    stepDown.isStepDownActive shouldBe false
    stepDown.errorThreshold shouldBe DEFAULT_STEP_DOWN_ERROR_THRESHOLD
  }

  @Test
  fun `Given step-down is off, When errors stay below the threshold, Then it stays off`() {
    // Arrange
    val stepDown: StepDownState = StepDownState()

    // Act
    val afterNone: StepDownState = stepDown.onError(roundErrorCount = 0)
    val afterOne: StepDownState = stepDown.onError(roundErrorCount = 1)

    // Assert
    afterNone.isStepDownActive shouldBe false
    afterOne.isStepDownActive shouldBe false
  }

  @Test
  fun `Given step-down is off, When errors reach or pass the threshold, Then it turns on`() {
    // Arrange
    val stepDown: StepDownState = StepDownState()

    // Act
    val atThreshold: StepDownState = stepDown.onError(roundErrorCount = 2)
    val aboveThreshold: StepDownState = stepDown.onError(roundErrorCount = 3)

    // Assert
    atThreshold.isStepDownActive shouldBe true
    aboveThreshold.isStepDownActive shouldBe true
  }

  @Test
  fun `Given step-down is on, When a later round has one error, Then it stays on`() {
    // Arrange
    val activeStepDown: StepDownState = StepDownState().onError(roundErrorCount = 2)

    // Act
    val afterError: StepDownState = activeStepDown.onError(roundErrorCount = 1)

    // Assert
    afterError.isStepDownActive shouldBe true
  }

  @Test
  fun `Given step-down is on, When a round is won with help, Then it stays on`() {
    // Arrange
    val activeStepDown: StepDownState = StepDownState(isStepDownActive = true)

    // Act
    val afterAssistedWin: StepDownState = activeStepDown.onSuccess(firstTry = false)

    // Assert
    afterAssistedWin.isStepDownActive shouldBe true
  }

  @Test
  fun `Given an assisted win with step-down on, When a round is won first try, Then it turns off`() {
    // Arrange
    val afterAssistedWin: StepDownState = StepDownState(isStepDownActive = true).onSuccess(firstTry = false)

    // Act
    val afterFirstTryWin: StepDownState = afterAssistedWin.onSuccess(firstTry = true)

    // Assert
    afterFirstTryWin.isStepDownActive shouldBe false
  }

  @Test
  fun `Given step-down is off, When a round is won, with or without help, Then it stays off`() {
    // Arrange
    val inactiveStepDown: StepDownState = StepDownState(isStepDownActive = false)

    // Act
    val afterAssistedWin: StepDownState = inactiveStepDown.onSuccess(firstTry = false)
    val afterFirstTryWin: StepDownState = inactiveStepDown.onSuccess(firstTry = true)

    // Assert
    afterAssistedWin.isStepDownActive shouldBe false
    afterFirstTryWin.isStepDownActive shouldBe false
  }

  @Test
  fun `Given a threshold of one, When one error is made, Then step-down turns on`() {
    // Arrange
    val strictStepDown: StepDownState = StepDownState(errorThreshold = 1)

    // Act
    val afterError: StepDownState = strictStepDown.onError(roundErrorCount = 1)

    // Assert
    afterError.isStepDownActive shouldBe true
  }

  @Test
  fun `Given a threshold of three, When two errors are made, Then step-down stays off`() {
    // Arrange
    val lenientStepDown: StepDownState = StepDownState(errorThreshold = 3)

    // Act
    val afterErrors: StepDownState = lenientStepDown.onError(roundErrorCount = 2)

    // Assert
    afterErrors.isStepDownActive shouldBe false
  }

  @Test
  fun `Given a threshold of three, When three errors are made, Then step-down turns on`() {
    // Arrange
    val lenientStepDown: StepDownState = StepDownState(errorThreshold = 3)

    // Act
    val afterErrors: StepDownState = lenientStepDown.onError(roundErrorCount = 3)

    // Assert
    afterErrors.isStepDownActive shouldBe true
  }
}
