package com.orthophonie.app.domain.usecase

import com.orthophonie.app.domain.model.CalibrationId
import com.orthophonie.app.domain.model.CarryoverPromptCatalog
import com.orthophonie.app.domain.model.DesignIssue
import com.orthophonie.app.domain.model.DesignPrincipleId
import com.orthophonie.app.domain.model.ExerciseMetadata
import com.orthophonie.app.domain.model.IcfDimension
import com.orthophonie.app.domain.model.InteractionPrimitive
import com.orthophonie.app.domain.model.InteractionTier
import com.orthophonie.app.domain.model.LearningPhase
import com.orthophonie.app.domain.model.LexiconAnswerResult
import com.orthophonie.app.domain.model.LexiconOption
import com.orthophonie.app.domain.model.LexiconRound
import com.orthophonie.app.domain.model.LexiconRoundPrompt
import com.orthophonie.app.domain.model.LexiconSessionState
import com.orthophonie.app.domain.model.LexiconStepType
import com.orthophonie.app.domain.model.LexiconTheme
import com.orthophonie.app.domain.model.LexiconThemeId
import com.orthophonie.app.domain.model.LexiconWordId
import com.orthophonie.app.domain.model.PillarId
import com.orthophonie.app.domain.model.VerificationStatus
import kotlin.random.Random

/**
 * Pure Kotlin state machine for a short, scaffolded `pillar.lexicon` session.
 *
 * Uses a configurable Match -> Select (picture) -> Select (written word) progression
 * with non-punitive errorless elimination and temporary step-down fallback on repeated errors.
 * Consolidation rounds re-check words from earlier rounds, with a second illustration of each word.
 */
object LexiconSessionEngine {
  private val DefaultStepProgression =
    listOf(
      LexiconStepType.MATCH_IDENTICAL,
      LexiconStepType.MATCH_IDENTICAL,
      LexiconStepType.SELECT_PICTURE_FROM_AUDIO_AND_WORD,
      LexiconStepType.SELECT_PICTURE_FROM_AUDIO,
      LexiconStepType.SELECT_PICTURE_FROM_AUDIO,
      LexiconStepType.SELECT_WORD_FROM_PICTURE,
    )

  private val LexiconIcfDimensions =
    setOf(
      IcfDimension.ACTIVITIES_PARTICIPATION,
      IcfDimension.BODY_FUNCTIONS_STRUCTURES,
    )

  private const val MIN_WORDS_FOR_DISTRACTORS = 4

  private val LexiconSourceRefs = listOf("SRC-BUCKLEY", "SRC-RONDAL-2013")

  private val LexiconDesignPrinciples =
    setOf(
      DesignPrincipleId.SPACED_RETRIEVAL,
      DesignPrincipleId.SCAFFOLDING_FADING,
      DesignPrincipleId.INFORMATIVE_FEEDBACK,
      DesignPrincipleId.INTRINSIC_MOTIVATION,
      DesignPrincipleId.ACTIVE_DOSAGE,
      DesignPrincipleId.TRANSFER_CO_ENGAGEMENT,
      DesignPrincipleId.VARIABILITY_INTERLEAVING,
    )

  private val LexiconCalibrations =
    setOf(
      CalibrationId.DS_PACED_SPACED_RETRIEVAL,
      CalibrationId.DS_VISUAL_ORTHOGRAPHIC_SCAFFOLDING,
      CalibrationId.DS_SHORT_PREDICTABLE_DOSAGE,
      CalibrationId.DS_SENSORY_COGNITIVE_PACING,
      CalibrationId.DS_SOCIAL_COMPETENCE_MOTIVATION,
      CalibrationId.DS_PARTNER_GENERALIZATION_BRIDGE,
      CalibrationId.DS_GRADUATED_VARIABILITY,
    )

  private val BaseDesignIssues = setOf(DesignIssue.UNINFORMATIVE_FEEDBACK)

  /**
   * Distinct words in a session of [roundCount] rounds. At least two, so a re-check is never back-to-back.
   */
  fun newWordCount(roundCount: Int): Int =
    scaleStepProgression(DefaultStepProgression, roundCount)
      .count { it.learningPhase == LearningPhase.ACQUISITION }
      .coerceAtLeast(2)
      .coerceAtMost(roundCount)

  fun createSession(
    theme: LexiconTheme,
    random: Random = Random.Default,
    sessionConfig: SessionConfig = SessionConfig(),
  ): LexiconSessionState {
    val words = theme.words.map { it.id }
    require(words.size >= MIN_WORDS_FOR_DISTRACTORS) {
      "A lexicon theme needs at least $MIN_WORDS_FOR_DISTRACTORS words to build distractors, found ${words.size}."
    }
    require(sessionConfig.roundCount in 1..words.size) {
      "roundCount must be in 1..${words.size}, found ${sessionConfig.roundCount}."
    }

    val progression = scaleStepProgression(DefaultStepProgression, sessionConfig.roundCount)
    val newWords = words.shuffled(random).take(newWordCount(sessionConfig.roundCount))
    // Rounds past the new words re-check them in first-seen order.
    val targets = List(sessionConfig.roundCount) { newWords[it % newWords.size] }
    val totalRounds = targets.size
    val rounds =
      targets.mapIndexed { index, targetId ->
        val stepType = progression[index]
        val distractorCount = (stepType.optionCount - 1).coerceAtMost(words.size - 1)
        val distractors =
          words
            .filter { it != targetId }
            .shuffled(random)
            .take(distractorCount)
        val options =
          (listOf(targetId) + distractors)
            .shuffled(random)
            .map { optionWordId ->
              LexiconOption(
                wordId = optionWordId,
                showPicture = stepType.optionShowsPicture,
                showWrittenWord = stepType.optionShowsWrittenWord,
              )
            }

        LexiconRound(
          index = index,
          totalRounds = totalRounds,
          prompt =
            LexiconRoundPrompt(
              targetWordId = targetId,
              stepType = stepType,
              metadata = metadataFor(theme.id, stepType),
            ),
          options = options,
          showsAlternateExemplar = index >= newWords.size,
        )
      }

    return LexiconSessionState(
      themeId = theme.id,
      rounds = rounds,
      sessionConfig = sessionConfig,
      stepDownState = StepDownState(errorThreshold = sessionConfig.stepDownErrorThreshold),
    )
  }

  fun submitAnswer(
    state: LexiconSessionState,
    selectedWordId: LexiconWordId,
  ): LexiconAnswerResult {
    val round = state.currentRound
    if (round == null || round.isCompleted || selectedWordId in round.eliminatedOptionIds) {
      return LexiconAnswerResult(state = state, isCorrect = false, wasIgnored = true)
    }

    val isValidOption = round.options.any { it.wordId == selectedWordId }
    if (!isValidOption) {
      return LexiconAnswerResult(state = state, isCorrect = false, wasIgnored = true)
    }

    val isCorrect = selectedWordId == round.prompt.targetWordId
    val updatedRound =
      if (isCorrect) {
        round.copy(isCompleted = true)
      } else {
        round.copy(
          eliminatedOptionIds = round.eliminatedOptionIds + selectedWordId,
          hadIncorrectAttempt = true,
          incorrectAttemptCount = round.incorrectAttemptCount + 1,
        )
      }
    val updatedStepDownState =
      if (isCorrect) {
        state.stepDownState.onSuccess(firstTry = !round.hadIncorrectAttempt)
      } else {
        state.stepDownState.onError(updatedRound.incorrectAttemptCount)
      }

    val updatedRounds =
      state.rounds.mapIndexed { index, existing ->
        if (index == state.currentRoundIndex) updatedRound else existing
      }
    return LexiconAnswerResult(
      state = state.copy(rounds = updatedRounds, stepDownState = updatedStepDownState),
      isCorrect = isCorrect,
      wasIgnored = false,
    )
  }

  fun advanceToNextRound(state: LexiconSessionState): LexiconSessionState {
    val round = state.currentRound ?: return state
    if (!round.isCompleted) return state

    val nextIndex = state.currentRoundIndex + 1
    if (nextIndex >= state.rounds.size) {
      return state.copy(isSessionFinished = true)
    }

    // Missed words keep visual support on re-check (calibration.ds_paced_spaced_retrieval),
    // and the familiar illustration: no new exemplar before mastery (calibration.ds_graduated_variability).
    // Choosing by first attempt is our inference (Draft), not a sourced finding.
    val nextTargetId = state.rounds[nextIndex].prompt.targetWordId
    val wasMissed =
      state.rounds.take(nextIndex).any { it.prompt.targetWordId == nextTargetId && it.hadIncorrectAttempt }
    val updatedRounds =
      if (state.stepDownState.isStepDownActive || wasMissed) {
        state.rounds.mapIndexed { index, existing ->
          if (index == nextIndex) {
            applyStepDown(existing, state.themeId).copy(showsAlternateExemplar = false)
          } else {
            existing
          }
        }
      } else {
        state.rounds
      }
    return state.copy(
      rounds = updatedRounds,
      currentRoundIndex = nextIndex,
    )
  }

  private fun stepDownStepType(stepType: LexiconStepType): LexiconStepType? =
    when (stepType) {
      LexiconStepType.SELECT_PICTURE_FROM_AUDIO -> LexiconStepType.SELECT_PICTURE_FROM_AUDIO_AND_WORD
      LexiconStepType.SELECT_WORD_FROM_PICTURE -> LexiconStepType.SELECT_PICTURE_FROM_AUDIO_AND_WORD
      LexiconStepType.SELECT_PICTURE_FROM_AUDIO_AND_WORD -> LexiconStepType.MATCH_IDENTICAL
      LexiconStepType.MATCH_IDENTICAL -> null
    }

  private fun applyStepDown(
    round: LexiconRound,
    themeId: LexiconThemeId,
  ): LexiconRound {
    val fallbackStepType = stepDownStepType(round.prompt.stepType) ?: return round
    val targetId = round.prompt.targetWordId
    val keepCount = fallbackStepType.optionCount.coerceAtMost(round.options.size)
    val distractorsToKeep =
      round.options
        .filter { it.wordId != targetId }
        .take(keepCount - 1)
        .map { it.wordId }
        .toSet()
    val fallbackOptions =
      round.options
        .filter { it.wordId == targetId || it.wordId in distractorsToKeep }
        .map { option ->
          option.copy(
            showPicture = fallbackStepType.optionShowsPicture,
            showWrittenWord = fallbackStepType.optionShowsWrittenWord,
          )
        }
    return round.copy(
      prompt =
        round.prompt.copy(
          stepType = fallbackStepType,
          metadata = metadataFor(themeId, fallbackStepType),
        ),
      options = fallbackOptions,
      isStepDownApplied = true,
    )
  }

  private fun metadataFor(
    themeId: LexiconThemeId,
    stepType: LexiconStepType,
  ): ExerciseMetadata {
    val issues =
      if (stepType == LexiconStepType.SELECT_PICTURE_FROM_AUDIO) {
        // Hides written word when TTS is available (conductive hearing / OME risk).
        BaseDesignIssues + DesignIssue.AUDIO_ONLY_PROMPT_RISK
      } else {
        BaseDesignIssues
      }
    return ExerciseMetadata(
      pillarId = PillarId.LEXICON,
      targetId = stepType.targetId,
      icfDimensions = LexiconIcfDimensions,
      interactionTier = InteractionTier.INDEPENDENT_APP_VERIFIABLE,
      primitiveId = InteractionPrimitive.RECEPTIVE_CHOICE,
      modalityIds = stepType.modalities,
      learningPhase = stepType.learningPhase,
      designPrincipleIds = LexiconDesignPrinciples,
      calibrationIds = LexiconCalibrations,
      sourceRefs = LexiconSourceRefs,
      verificationStatus = VerificationStatus.CLINICALLY_VERIFIED,
      generalizationPromptId = CarryoverPromptCatalog.forLexicon(themeId, stepType.targetId).ontologyId,
      knownDesignIssues = issues,
    )
  }
}
