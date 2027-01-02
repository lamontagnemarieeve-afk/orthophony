package com.orthophonie.app.domain.model

import com.orthophonie.app.domain.usecase.SessionConfig
import com.orthophonie.app.domain.usecase.StepDownState

/**
 * Starter lexical themes grounded in everyday functional vocabulary.
 */
enum class LexiconThemeId(
  val ontologyKey: String,
) {
  HYGIENE("theme.hygiene"),
  ANIMALS("theme.animals"),
}

/**
 * Stable identifiers for concrete vocabulary items decoupled from localized strings.
 */
enum class LexiconWordId(
  val themeId: LexiconThemeId,
) {
  TOOTHBRUSH(LexiconThemeId.HYGIENE),
  SOAP(LexiconThemeId.HYGIENE),
  TOWEL(LexiconThemeId.HYGIENE),
  WATER(LexiconThemeId.HYGIENE),
  BATH(LexiconThemeId.HYGIENE),
  COMB(LexiconThemeId.HYGIENE),
  CAT(LexiconThemeId.ANIMALS),
  DOG(LexiconThemeId.ANIMALS),
  BIRD(LexiconThemeId.ANIMALS),
  FISH(LexiconThemeId.ANIMALS),
  COW(LexiconThemeId.ANIMALS),
  RABBIT(LexiconThemeId.ANIMALS),
  ELEPHANT(LexiconThemeId.ANIMALS),
  BUTTERFLY(LexiconThemeId.ANIMALS),
  KANGAROO(LexiconThemeId.ANIMALS),
}

data class LexiconWord(
  val id: LexiconWordId,
  val themeId: LexiconThemeId = id.themeId,
)

data class LexiconTheme(
  val id: LexiconThemeId,
  val words: List<LexiconWord>,
)

/**
 * Progressive Match -> Select hierarchy grounded in Buckley (See and Learn) and Rondal.
 */
enum class LexiconStepType(
  val targetId: TargetId,
  val learningPhase: LearningPhase,
  val optionCount: Int,
  val promptShowsPicture: Boolean,
  val promptShowsWrittenWord: Boolean,
  val optionShowsPicture: Boolean,
  val optionShowsWrittenWord: Boolean,
  val modalities: Set<SupportModality>,
) {
  MATCH_IDENTICAL(
    targetId = TargetId.LEXICAL_MATCHING,
    learningPhase = LearningPhase.ACQUISITION,
    optionCount = 3,
    promptShowsPicture = true,
    promptShowsWrittenWord = true,
    optionShowsPicture = true,
    optionShowsWrittenWord = true,
    modalities =
      setOf(
        SupportModality.AAC_PICTOGRAM,
        SupportModality.ORTHOGRAPHIC_PRINT,
        SupportModality.SPOKEN_AUDIO,
      ),
  ),
  SELECT_PICTURE_FROM_AUDIO_AND_WORD(
    targetId = TargetId.RECEPTIVE_WORD_SELECTION,
    learningPhase = LearningPhase.ACQUISITION,
    optionCount = 3,
    promptShowsPicture = false,
    promptShowsWrittenWord = true,
    optionShowsPicture = true,
    optionShowsWrittenWord = false,
    modalities =
      setOf(
        SupportModality.SPOKEN_AUDIO,
        SupportModality.ORTHOGRAPHIC_PRINT,
        SupportModality.AAC_PICTOGRAM,
      ),
  ),
  SELECT_PICTURE_FROM_AUDIO(
    targetId = TargetId.RECEPTIVE_WORD_SELECTION,
    learningPhase = LearningPhase.CONSOLIDATION,
    optionCount = 4,
    promptShowsPicture = false,
    promptShowsWrittenWord = false,
    optionShowsPicture = true,
    optionShowsWrittenWord = false,
    modalities =
      setOf(
        SupportModality.SPOKEN_AUDIO,
        SupportModality.AAC_PICTOGRAM,
      ),
  ),
  SELECT_WORD_FROM_PICTURE(
    targetId = TargetId.RECEPTIVE_WORD_SELECTION,
    learningPhase = LearningPhase.CONSOLIDATION,
    optionCount = 3,
    promptShowsPicture = true,
    promptShowsWrittenWord = false,
    optionShowsPicture = false,
    optionShowsWrittenWord = true,
    modalities =
      setOf(
        SupportModality.AAC_PICTOGRAM,
        SupportModality.ORTHOGRAPHIC_PRINT,
        SupportModality.SPOKEN_AUDIO,
      ),
  ),
}

data class LexiconOption(
  val wordId: LexiconWordId,
  val showPicture: Boolean,
  val showWrittenWord: Boolean,
)

data class LexiconRoundPrompt(
  val targetWordId: LexiconWordId,
  val stepType: LexiconStepType,
  val metadata: ExerciseMetadata,
)

data class LexiconRound(
  val index: Int,
  val totalRounds: Int,
  val prompt: LexiconRoundPrompt,
  val options: List<LexiconOption>,
  val eliminatedOptionIds: Set<LexiconWordId> = emptySet(),
  val isCompleted: Boolean = false,
  val hadIncorrectAttempt: Boolean = false,
  val incorrectAttemptCount: Int = 0,
  val isStepDownApplied: Boolean = false,
  val showsAlternateExemplar: Boolean = false,
)

data class LexiconSessionState(
  val themeId: LexiconThemeId,
  val rounds: List<LexiconRound>,
  val currentRoundIndex: Int = 0,
  val isSessionFinished: Boolean = false,
  val sessionConfig: SessionConfig = SessionConfig(),
  val stepDownState: StepDownState = StepDownState(errorThreshold = sessionConfig.stepDownErrorThreshold),
) {
  val currentRound: LexiconRound?
    get() = if (isSessionFinished) null else rounds.getOrNull(currentRoundIndex)

  val completedCount: Int
    get() = rounds.count { it.isCompleted }

  val practicedWordIds: List<LexiconWordId>
    get() = rounds.map { it.prompt.targetWordId }
}

data class LexiconAnswerResult(
  val state: LexiconSessionState,
  val isCorrect: Boolean,
  val wasIgnored: Boolean,
)
