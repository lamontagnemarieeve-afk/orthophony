package com.orthophonie.app.domain.model

import com.orthophonie.app.domain.usecase.SessionConfig
import com.orthophonie.app.domain.usecase.StepDownState

/**
 * Role grouping for visual/written word tiles used in the expressive "Who is it?"
 * (*Qui est-ce ?*) tile-built description mode.
 */
enum class DescriptionTileRole {
  SUBJECT,
  VERB,
  POSITIVE_TRAIT,
  CONNECTOR,
  NEGATION_TRAIT,
}

/**
 * Language-neutral word/phrase tiles combined sequentially (`primitive.sequence_ordering`)
 * to form a unique character description.
 */
enum class DescriptionTileId(
  val role: DescriptionTileRole,
) {
  SUBJECT_HE(DescriptionTileRole.SUBJECT),
  SUBJECT_SHE(DescriptionTileRole.SUBJECT),
  VERB_HAS(DescriptionTileRole.VERB),
  VERB_WEARS(DescriptionTileRole.VERB),
  TRAIT_BLOND_HAIR(DescriptionTileRole.POSITIVE_TRAIT),
  TRAIT_BROWN_HAIR(DescriptionTileRole.POSITIVE_TRAIT),
  TRAIT_GLASSES(DescriptionTileRole.POSITIVE_TRAIT),
  TRAIT_HAT(DescriptionTileRole.POSITIVE_TRAIT),
  CONNECTOR_AND(DescriptionTileRole.CONNECTOR),
  TRAIT_NO_GLASSES(DescriptionTileRole.NEGATION_TRAIT),
  TRAIT_NO_HAT(DescriptionTileRole.NEGATION_TRAIT),
}

/**
 * Progressive complexity levels for tile-built descriptions.
 * - [SIMPLE_CLAUSE]: 3-candidate board solvable with a 3-tile clause (e.g. `[Il] [porte] [un chapeau]`).
 * - [COMPOUND_OR_NEGATION]: 4-candidate board requiring 2 traits or negation to be unique.
 */
enum class GuessWhoDescribeStepType(
  val candidateCount: Int,
) {
  SIMPLE_CLAUSE(candidateCount = 3),
  COMPOUND_OR_NEGATION(candidateCount = 4),
}

enum class DescriptionSyntaxIssue {
  MISSING_SUBJECT,
  MISSING_VERB,
  MISSING_TRAIT,
  WRONG_ORDER,
  VERB_TRAIT_MISMATCH,
  DUPLICATE_TRAIT,
  CONTRADICTION,
}

/**
 * Deterministic evaluation outcome for a tile sequence against a target and candidate board.
 */
sealed interface DescriptionCheckResult {
  data object Empty : DescriptionCheckResult

  data class SyntaxProblem(
    val issue: DescriptionSyntaxIssue,
  ) : DescriptionCheckResult

  data class DoesNotMatchTarget(
    val matchingCharacterIds: Set<GuessWhoCharacterId>,
  ) : DescriptionCheckResult

  data class Ambiguous(
    val matchingCharacterIds: Set<GuessWhoCharacterId>,
  ) : DescriptionCheckResult

  data class UniqueMatch(
    val characterId: GuessWhoCharacterId,
  ) : DescriptionCheckResult
}

data class GuessWhoDescribeRound(
  val index: Int,
  val totalRounds: Int,
  val targetCharacter: GuessWhoCharacter,
  val candidates: List<GuessWhoCharacter>,
  val stepType: GuessWhoDescribeStepType,
  val metadata: ExerciseMetadata,
  val selectedTiles: List<DescriptionTileId> = emptyList(),
  val lastCheckResult: DescriptionCheckResult? = null,
  val isCompleted: Boolean = false,
  val hadIncorrectAttempt: Boolean = false,
  val incorrectAttemptCount: Int = 0,
  val isStepDownApplied: Boolean = false,
  val isStarterModelVisible: Boolean = false,
)

data class GuessWhoDescribeSessionState(
  val rounds: List<GuessWhoDescribeRound>,
  val looks: Map<GuessWhoCharacterId, CharacterLooks>,
  val currentRoundIndex: Int = 0,
  val isSessionFinished: Boolean = false,
  val languageCode: String = "fr",
  val sessionConfig: SessionConfig = SessionConfig(),
  val stepDownState: StepDownState = StepDownState(errorThreshold = sessionConfig.stepDownErrorThreshold),
) {
  val currentRound: GuessWhoDescribeRound?
    get() = if (isSessionFinished) null else rounds.getOrNull(currentRoundIndex)

  val completedCount: Int
    get() = rounds.count { it.isCompleted }

  val targetCharacters: List<GuessWhoCharacter>
    get() = rounds.map { it.targetCharacter }
}

data class GuessWhoDescribeSubmitResult(
  val state: GuessWhoDescribeSessionState,
  val result: DescriptionCheckResult,
  val isUniqueSuccess: Boolean,
  val wasIgnored: Boolean,
)
