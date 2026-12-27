package com.orthophonie.app.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class EvaluationModelsTest {
  @Test
  fun computePillarEvaluations_emptyRecords_returnsAllSixPillarsWithNoPercent() {
    val evaluations = computePillarEvaluations(emptyList())

    assertEquals(PillarId.entries, evaluations.map { it.pillarId })
    evaluations.forEach { evaluation ->
      assertEquals(0, evaluation.recentRoundCount)
      assertEquals(0, evaluation.recentFirstTrySuccessCount)
      assertEquals(0, evaluation.allTimeRoundCount)
      assertEquals(0, evaluation.allTimeFirstTrySuccessCount)
      assertNull(evaluation.recentFirstTryPercent)
      assertNull(evaluation.recentFirstTryFraction)
    }
  }

  @Test
  fun computePillarEvaluations_capsRecentWindowAtFiftyAndKeepsAllTimeTotals() {
    val records =
      buildList {
        // 10 older failures that fall outside the 50-round recent window.
        repeat(10) { index ->
          add(EvaluationRecord(PillarId.LEXICON, firstTrySuccess = false, timestampMs = index.toLong()))
        }
        // 50 recent rounds: 30 successes, 20 failures -> 60% recent rate.
        repeat(30) { index ->
          add(EvaluationRecord(PillarId.LEXICON, firstTrySuccess = true, timestampMs = 100L + index))
        }
        repeat(20) { index ->
          add(EvaluationRecord(PillarId.LEXICON, firstTrySuccess = false, timestampMs = 200L + index))
        }
        // 3 morphosyntax rounds: 2 successes, 1 failure -> 67% rounded.
        add(EvaluationRecord(PillarId.MORPHOSYNTAX, firstTrySuccess = true, timestampMs = 300L))
        add(EvaluationRecord(PillarId.MORPHOSYNTAX, firstTrySuccess = false, timestampMs = 301L))
        add(EvaluationRecord(PillarId.MORPHOSYNTAX, firstTrySuccess = true, timestampMs = 302L))
      }

    val byPillar = computePillarEvaluations(records).associateBy { it.pillarId }

    val lexicon = byPillar.getValue(PillarId.LEXICON)
    assertEquals(50, lexicon.recentRoundCount)
    assertEquals(30, lexicon.recentFirstTrySuccessCount)
    assertEquals(60, lexicon.recentFirstTryPercent)
    assertEquals(60, lexicon.allTimeRoundCount)
    assertEquals(30, lexicon.allTimeFirstTrySuccessCount)

    val morphosyntax = byPillar.getValue(PillarId.MORPHOSYNTAX)
    assertEquals(3, morphosyntax.recentRoundCount)
    assertEquals(2, morphosyntax.recentFirstTrySuccessCount)
    assertEquals(67, morphosyntax.recentFirstTryPercent)
    assertEquals(3, morphosyntax.allTimeRoundCount)
    assertEquals(2, morphosyntax.allTimeFirstTrySuccessCount)

    val memory = byPillar.getValue(PillarId.VERBAL_WORKING_MEMORY)
    assertNull(memory.recentFirstTryPercent)
  }
}
