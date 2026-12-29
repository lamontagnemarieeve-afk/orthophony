package com.orthophonie.app.domain.usecase

import com.orthophonie.app.domain.model.GuessWhoDescribeStepType
import com.orthophonie.app.domain.model.GuessWhoStepType
import com.orthophonie.app.domain.model.LexiconStepType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionAdaptationTest {
  private val lexiconSteps =
    listOf(
      LexiconStepType.MATCH_IDENTICAL,
      LexiconStepType.MATCH_IDENTICAL,
      LexiconStepType.SELECT_PICTURE_FROM_AUDIO_AND_WORD,
      LexiconStepType.SELECT_PICTURE_FROM_AUDIO,
      LexiconStepType.SELECT_PICTURE_FROM_AUDIO,
      LexiconStepType.SELECT_WORD_FROM_PICTURE,
    )

  private val guessWhoSteps =
    listOf(
      GuessWhoStepType.ONE_TRAIT,
      GuessWhoStepType.ONE_TRAIT,
      GuessWhoStepType.TWO_TRAITS,
      GuessWhoStepType.TWO_TRAITS,
      GuessWhoStepType.THREE_TRAITS_WITH_NEGATION,
      GuessWhoStepType.THREE_TRAITS_WITH_NEGATION,
    )

  private val describeSteps =
    listOf(
      GuessWhoDescribeStepType.SIMPLE_CLAUSE,
      GuessWhoDescribeStepType.SIMPLE_CLAUSE,
      GuessWhoDescribeStepType.COMPOUND_OR_NEGATION,
      GuessWhoDescribeStepType.COMPOUND_OR_NEGATION,
      GuessWhoDescribeStepType.COMPOUND_OR_NEGATION,
      GuessWhoDescribeStepType.COMPOUND_OR_NEGATION,
    )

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
  fun scaleStepProgression_preservesLexiconRampAcrossOneToSixRounds() {
    assertEquals(
      listOf(LexiconStepType.MATCH_IDENTICAL),
      scaleStepProgression(lexiconSteps, 1),
    )
    assertEquals(
      listOf(LexiconStepType.MATCH_IDENTICAL, LexiconStepType.SELECT_WORD_FROM_PICTURE),
      scaleStepProgression(lexiconSteps, 2),
    )
    assertEquals(
      listOf(
        LexiconStepType.MATCH_IDENTICAL,
        LexiconStepType.SELECT_PICTURE_FROM_AUDIO_AND_WORD,
        LexiconStepType.SELECT_WORD_FROM_PICTURE,
      ),
      scaleStepProgression(lexiconSteps, 3),
    )
    assertEquals(
      listOf(
        LexiconStepType.MATCH_IDENTICAL,
        LexiconStepType.MATCH_IDENTICAL,
        LexiconStepType.SELECT_PICTURE_FROM_AUDIO,
        LexiconStepType.SELECT_WORD_FROM_PICTURE,
      ),
      scaleStepProgression(lexiconSteps, 4),
    )
    assertEquals(
      listOf(
        LexiconStepType.MATCH_IDENTICAL,
        LexiconStepType.MATCH_IDENTICAL,
        LexiconStepType.SELECT_PICTURE_FROM_AUDIO_AND_WORD,
        LexiconStepType.SELECT_PICTURE_FROM_AUDIO,
        LexiconStepType.SELECT_WORD_FROM_PICTURE,
      ),
      scaleStepProgression(lexiconSteps, 5),
    )
    assertEquals(lexiconSteps, scaleStepProgression(lexiconSteps, 6))
  }

  @Test
  fun scaleStepProgression_preservesMorphosyntaxReceptiveRampAcrossOneToSixRounds() {
    assertEquals(
      listOf(GuessWhoStepType.ONE_TRAIT),
      scaleStepProgression(guessWhoSteps, 1),
    )
    assertEquals(
      listOf(GuessWhoStepType.ONE_TRAIT, GuessWhoStepType.THREE_TRAITS_WITH_NEGATION),
      scaleStepProgression(guessWhoSteps, 2),
    )
    assertEquals(
      listOf(
        GuessWhoStepType.ONE_TRAIT,
        GuessWhoStepType.TWO_TRAITS,
        GuessWhoStepType.THREE_TRAITS_WITH_NEGATION,
      ),
      scaleStepProgression(guessWhoSteps, 3),
    )
    assertEquals(
      listOf(
        GuessWhoStepType.ONE_TRAIT,
        GuessWhoStepType.ONE_TRAIT,
        GuessWhoStepType.TWO_TRAITS,
        GuessWhoStepType.THREE_TRAITS_WITH_NEGATION,
      ),
      scaleStepProgression(guessWhoSteps, 4),
    )
    assertEquals(
      listOf(
        GuessWhoStepType.ONE_TRAIT,
        GuessWhoStepType.ONE_TRAIT,
        GuessWhoStepType.TWO_TRAITS,
        GuessWhoStepType.TWO_TRAITS,
        GuessWhoStepType.THREE_TRAITS_WITH_NEGATION,
      ),
      scaleStepProgression(guessWhoSteps, 5),
    )
    assertEquals(guessWhoSteps, scaleStepProgression(guessWhoSteps, 6))
  }

  @Test
  fun scaleStepProgression_preservesMorphosyntaxExpressiveRampAcrossOneToSixRounds() {
    assertEquals(
      listOf(GuessWhoDescribeStepType.SIMPLE_CLAUSE),
      scaleStepProgression(describeSteps, 1),
    )
    assertEquals(
      listOf(GuessWhoDescribeStepType.SIMPLE_CLAUSE, GuessWhoDescribeStepType.COMPOUND_OR_NEGATION),
      scaleStepProgression(describeSteps, 2),
    )
    assertEquals(
      listOf(
        GuessWhoDescribeStepType.SIMPLE_CLAUSE,
        GuessWhoDescribeStepType.COMPOUND_OR_NEGATION,
        GuessWhoDescribeStepType.COMPOUND_OR_NEGATION,
      ),
      scaleStepProgression(describeSteps, 3),
    )
    assertEquals(
      listOf(
        GuessWhoDescribeStepType.SIMPLE_CLAUSE,
        GuessWhoDescribeStepType.SIMPLE_CLAUSE,
        GuessWhoDescribeStepType.COMPOUND_OR_NEGATION,
        GuessWhoDescribeStepType.COMPOUND_OR_NEGATION,
      ),
      scaleStepProgression(describeSteps, 4),
    )
    assertEquals(
      listOf(
        GuessWhoDescribeStepType.SIMPLE_CLAUSE,
        GuessWhoDescribeStepType.SIMPLE_CLAUSE,
        GuessWhoDescribeStepType.COMPOUND_OR_NEGATION,
        GuessWhoDescribeStepType.COMPOUND_OR_NEGATION,
        GuessWhoDescribeStepType.COMPOUND_OR_NEGATION,
      ),
      scaleStepProgression(describeSteps, 5),
    )
    assertEquals(describeSteps, scaleStepProgression(describeSteps, 6))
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
