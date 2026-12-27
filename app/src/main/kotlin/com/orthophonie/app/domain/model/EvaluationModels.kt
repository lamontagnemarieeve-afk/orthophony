package com.orthophonie.app.domain.model

/**
 * Default number of most recent completed rounds per pillar shown in the current evaluation window.
 */
const val EVALUATION_RECENT_WINDOW_SIZE = 50

/**
 * Privacy-safe, append-only outcome of a single completed (or attempted and skipped) exercise round.
 * Stores no PII, words, character IDs, or transcripts.
 */
data class EvaluationRecord(
  val pillarId: PillarId,
  val firstTrySuccess: Boolean,
  val timestampMs: Long,
)

/**
 * Objective descriptive summary of a person's recorded practice for a single clinical pillar.
 * Intentionally carries no clinical labels (e.g., "strength"/"weakness") so interpretation stays
 * with caregivers and clinicians.
 */
data class PillarEvaluation(
  val pillarId: PillarId,
  val recentRoundCount: Int,
  val recentFirstTrySuccessCount: Int,
  val allTimeRoundCount: Int,
  val allTimeFirstTrySuccessCount: Int,
) {
  /** First-try success percentage (0..100) over the recent window, or null when no rounds exist. */
  val recentFirstTryPercent: Int?
    get() =
      if (recentRoundCount == 0) {
        null
      } else {
        (recentFirstTrySuccessCount * PERCENT_MAX + recentRoundCount / 2) / recentRoundCount
      }

  /** Normalized progress fraction (0f..1f) over the recent window, or null when no rounds exist. */
  val recentFirstTryFraction: Float?
    get() =
      if (recentRoundCount == 0) {
        null
      } else {
        recentFirstTrySuccessCount.toFloat() / recentRoundCount.toFloat()
      }

  private companion object {
    const val PERCENT_MAX = 100
  }
}

/**
 * Aggregates [records] per [PillarId] in canonical ontology order (`docs/ontology/concepts.md`).
 * Uses the last [windowSize] records per pillar for `recent*` counts while preserving all-time totals.
 */
fun computePillarEvaluations(
  records: List<EvaluationRecord>,
  windowSize: Int = EVALUATION_RECENT_WINDOW_SIZE,
): List<PillarEvaluation> {
  require(windowSize > 0) { "windowSize must be positive, was $windowSize." }
  val byPillar = records.groupBy { it.pillarId }
  return PillarId.entries.map { pillarId ->
    val pillarRecords = byPillar[pillarId].orEmpty()
    val recentRecords = pillarRecords.takeLast(windowSize)
    PillarEvaluation(
      pillarId = pillarId,
      recentRoundCount = recentRecords.size,
      recentFirstTrySuccessCount = recentRecords.count { it.firstTrySuccess },
      allTimeRoundCount = pillarRecords.size,
      allTimeFirstTrySuccessCount = pillarRecords.count { it.firstTrySuccess },
    )
  }
}
