package com.orthophonie.app.domain.model

import com.orthophonie.app.domain.usecase.SessionConfig
import com.orthophonie.app.domain.usecase.StepDownState

/**
 * Difficulty ladder for `target.vwm_visual_anchored_span`, easiest first.
 *
 * Span lengths are `Draft` engineering presets, not clinical thresholds (`concepts.md` §10.2).
 */
enum class MemorySpanStepType(
  val spanLength: Int,
  val distractorCount: Int,
  val learningPhase: LearningPhase,
) {
  TWO_ITEMS(spanLength = 2, distractorCount = 0, learningPhase = LearningPhase.ACQUISITION),
  TWO_ITEMS_WITH_DISTRACTOR(spanLength = 2, distractorCount = 1, learningPhase = LearningPhase.CONSOLIDATION),
  THREE_ITEMS_WITH_DISTRACTOR(spanLength = 3, distractorCount = 1, learningPhase = LearningPhase.CONSOLIDATION),
}

data class MemorySpanRound(
  val index: Int,
  val totalRounds: Int,
  val stepType: MemorySpanStepType,
  /** Words to recall, in presentation order. */
  val sequence: List<LexiconWordId>,
  /** Response cards: the sequence plus any distractors, shuffled. */
  val options: List<LexiconWordId>,
  val metadata: ExerciseMetadata,
  val placedCount: Int = 0,
  val eliminatedOptionIds: Set<LexiconWordId> = emptySet(),
  val incorrectAttemptCount: Int = 0,
  val isStepDownApplied: Boolean = false,
) {
  val isCompleted: Boolean
    get() = placedCount == sequence.size

  val hadIncorrectAttempt: Boolean
    get() = incorrectAttemptCount > 0

  val placedWordIds: List<LexiconWordId>
    get() = sequence.take(placedCount)

  /** Cards that still accept a tap: not yet placed or eliminated, in a round still open. */
  val tappableWordIds: List<LexiconWordId>
    get() = if (isCompleted) emptyList() else options - placedWordIds.toSet() - eliminatedOptionIds
}

data class MemorySpanSessionState(
  val rounds: List<MemorySpanRound>,
  val currentRoundIndex: Int = 0,
  val isSessionFinished: Boolean = false,
  val sessionConfig: SessionConfig = SessionConfig(),
  val stepDownState: StepDownState = StepDownState(errorThreshold = sessionConfig.stepDownErrorThreshold),
) {
  val currentRound: MemorySpanRound?
    get() = if (isSessionFinished) null else rounds.getOrNull(currentRoundIndex)
}

data class MemorySpanAnswerResult(
  val state: MemorySpanSessionState,
  val isCorrect: Boolean,
  val wasIgnored: Boolean,
)
