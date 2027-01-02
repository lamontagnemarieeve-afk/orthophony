package com.orthophonie.app.domain.model

import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import org.junit.Test

class EvaluationModelsTest {
  @Test
  fun `Given no recorded rounds, When pillars are evaluated, Then all pillars are listed`() {
    // Arrange
    val noRounds: List<EvaluationRecord> = emptyList()

    // Act
    val evaluations: List<PillarEvaluation> = computePillarEvaluations(noRounds)

    // Assert
    evaluations.map { it.pillarId } shouldBe PillarId.entries
  }

  @Test
  fun `Given no recorded rounds, When pillars are evaluated, Then every round count is zero`() {
    // Arrange
    val noRounds: List<EvaluationRecord> = emptyList()

    // Act
    val evaluations: List<PillarEvaluation> = computePillarEvaluations(noRounds)

    // Assert
    evaluations.forEach { evaluation ->
      evaluation.recentRoundCount shouldBe 0
      evaluation.recentFirstTrySuccessCount shouldBe 0
      evaluation.allTimeRoundCount shouldBe 0
      evaluation.allTimeFirstTrySuccessCount shouldBe 0
    }
  }

  @Test
  fun `Given no recorded rounds, When pillars are evaluated, Then no success rate is shown`() {
    // Arrange
    val noRounds: List<EvaluationRecord> = emptyList()

    // Act
    val evaluations: List<PillarEvaluation> = computePillarEvaluations(noRounds)

    // Assert
    evaluations.forEach { evaluation ->
      evaluation.recentFirstTryPercent.shouldBeNull()
      evaluation.recentFirstTryFraction.shouldBeNull()
    }
  }

  @Test
  fun `Given more than fifty rounds, When the pillar is evaluated, Then only the last fifty are recent`() {
    // Arrange
    val lexiconHistory: List<EvaluationRecord> = fortyOldFailuresThenThirtySuccessesAndTwentyFailures()

    // Act
    val lexicon: PillarEvaluation = evaluationOf(PillarId.LEXICON, lexiconHistory)

    // Assert
    lexicon.recentRoundCount shouldBe 50
    lexicon.recentFirstTrySuccessCount shouldBe 30
    lexicon.recentFirstTryPercent shouldBe 60
  }

  @Test
  fun `Given more than fifty rounds, When the pillar is evaluated, Then all-time totals keep every round`() {
    // Arrange
    val lexiconHistory: List<EvaluationRecord> = fortyOldFailuresThenThirtySuccessesAndTwentyFailures()

    // Act
    val lexicon: PillarEvaluation = evaluationOf(PillarId.LEXICON, lexiconHistory)

    // Assert
    lexicon.allTimeRoundCount shouldBe 90
    lexicon.allTimeFirstTrySuccessCount shouldBe 30
  }

  @Test
  fun `Given two successes in three rounds, When the pillar is evaluated, Then the recent rate rounds to 67`() {
    // Arrange
    val mixedHistory: List<EvaluationRecord> =
      fortyOldFailuresThenThirtySuccessesAndTwentyFailures() + twoSuccessesInThreeMorphosyntaxRounds()

    // Act
    val morphosyntax: PillarEvaluation = evaluationOf(PillarId.MORPHOSYNTAX, mixedHistory)

    // Assert
    morphosyntax.recentRoundCount shouldBe 3
    morphosyntax.recentFirstTrySuccessCount shouldBe 2
    morphosyntax.recentFirstTryPercent shouldBe 67
  }

  @Test
  fun `Given rounds in two pillars, When the smaller one is evaluated, Then its totals count only its own`() {
    // Arrange
    val mixedHistory: List<EvaluationRecord> =
      fortyOldFailuresThenThirtySuccessesAndTwentyFailures() + twoSuccessesInThreeMorphosyntaxRounds()

    // Act
    val morphosyntax: PillarEvaluation = evaluationOf(PillarId.MORPHOSYNTAX, mixedHistory)

    // Assert
    morphosyntax.allTimeRoundCount shouldBe 3
    morphosyntax.allTimeFirstTrySuccessCount shouldBe 2
  }

  @Test
  fun `Given rounds in other pillars only, When a pillar is evaluated, Then it has no recent success rate`() {
    // Arrange
    val otherPillarsHistory: List<EvaluationRecord> =
      fortyOldFailuresThenThirtySuccessesAndTwentyFailures() + twoSuccessesInThreeMorphosyntaxRounds()

    // Act
    val memory: PillarEvaluation = evaluationOf(PillarId.VERBAL_WORKING_MEMORY, otherPillarsHistory)

    // Assert
    memory.recentFirstTryPercent.shouldBeNull()
  }

  /** The forty oldest rounds fall outside the fifty-round recent window; the recent rate is 60%. */
  private fun fortyOldFailuresThenThirtySuccessesAndTwentyFailures(): List<EvaluationRecord> =
    lexiconRounds(count = 40, firstTrySuccess = false, startMs = 0L) +
      lexiconRounds(count = 30, firstTrySuccess = true, startMs = 100L) +
      lexiconRounds(count = 20, firstTrySuccess = false, startMs = 200L)

  private fun lexiconRounds(
    count: Int,
    firstTrySuccess: Boolean,
    startMs: Long,
  ): List<EvaluationRecord> =
    List(count) { index -> EvaluationRecord(PillarId.LEXICON, firstTrySuccess, timestampMs = startMs + index) }

  private fun twoSuccessesInThreeMorphosyntaxRounds(): List<EvaluationRecord> =
    listOf(
      EvaluationRecord(PillarId.MORPHOSYNTAX, firstTrySuccess = true, timestampMs = 300L),
      EvaluationRecord(PillarId.MORPHOSYNTAX, firstTrySuccess = false, timestampMs = 301L),
      EvaluationRecord(PillarId.MORPHOSYNTAX, firstTrySuccess = true, timestampMs = 302L),
    )

  private fun evaluationOf(
    pillarId: PillarId,
    history: List<EvaluationRecord>,
  ): PillarEvaluation = computePillarEvaluations(history).single { it.pillarId == pillarId }
}
