package com.orthophonie.app.domain.model

/**
 * Structured character traits extracted from a recognized utterance.
 * Null fields mean the trait was not mentioned or not recognized.
 */
data class ParsedVoiceTraits(
  val rawText: String,
  val normalizedText: String,
  val gender: CharacterGender? = null,
  val hairColor: HairColor? = null,
  val hasGlasses: Boolean? = null,
  val hasHat: Boolean? = null,
  val hasContradiction: Boolean = false,
) {
  val hasAnyTrait: Boolean
    get() = gender != null || hairColor != null || hasGlasses != null || hasHat != null || hasContradiction
}

/**
 * Evaluation outcome for a spoken description against the round's target and candidate board.
 */
sealed interface VoiceCheckResult {
  data object Empty : VoiceCheckResult

  data class NoTraitsRecognized(
    val parsed: ParsedVoiceTraits,
  ) : VoiceCheckResult

  data class Contradiction(
    val parsed: ParsedVoiceTraits,
  ) : VoiceCheckResult

  data class DoesNotMatchTarget(
    val matchingCharacterIds: Set<GuessWhoCharacterId>,
    val parsed: ParsedVoiceTraits,
  ) : VoiceCheckResult

  data class Ambiguous(
    val matchingCharacterIds: Set<GuessWhoCharacterId>,
    val parsed: ParsedVoiceTraits,
  ) : VoiceCheckResult

  data class UniqueMatch(
    val characterId: GuessWhoCharacterId,
    val parsed: ParsedVoiceTraits,
  ) : VoiceCheckResult
}

data class GuessWhoVoiceRound(
  val index: Int,
  val totalRounds: Int,
  val targetCharacter: GuessWhoCharacter,
  val candidates: List<GuessWhoCharacter>,
  val stepType: GuessWhoDescribeStepType,
  val metadata: ExerciseMetadata,
  val lastTranscript: String? = null,
  val lastCheckResult: VoiceCheckResult? = null,
  val isCompleted: Boolean = false,
  val hadIncorrectAttempt: Boolean = false,
)

data class GuessWhoVoiceSessionState(
  val rounds: List<GuessWhoVoiceRound>,
  val looks: Map<GuessWhoCharacterId, CharacterLooks>,
  val currentRoundIndex: Int = 0,
  val isSessionFinished: Boolean = false,
  val languageCode: String = "fr",
) {
  val currentRound: GuessWhoVoiceRound?
    get() = if (isSessionFinished) null else rounds.getOrNull(currentRoundIndex)

  val completedCount: Int
    get() = rounds.count { it.isCompleted }

  val targetCharacters: List<GuessWhoCharacter>
    get() = rounds.map { it.targetCharacter }
}

data class GuessWhoVoiceSubmitResult(
  val state: GuessWhoVoiceSessionState,
  val result: VoiceCheckResult,
  val isUniqueSuccess: Boolean,
  val wasIgnored: Boolean,
)
