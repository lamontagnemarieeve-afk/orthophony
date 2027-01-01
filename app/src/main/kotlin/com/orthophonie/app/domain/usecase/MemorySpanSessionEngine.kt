package com.orthophonie.app.domain.usecase

import com.orthophonie.app.domain.model.CalibrationId
import com.orthophonie.app.domain.model.CarryoverPromptId
import com.orthophonie.app.domain.model.DesignIssue
import com.orthophonie.app.domain.model.DesignPrincipleId
import com.orthophonie.app.domain.model.ExerciseMetadata
import com.orthophonie.app.domain.model.IcfDimension
import com.orthophonie.app.domain.model.InteractionPrimitive
import com.orthophonie.app.domain.model.InteractionTier
import com.orthophonie.app.domain.model.LexiconWordId
import com.orthophonie.app.domain.model.MemorySpanAnswerResult
import com.orthophonie.app.domain.model.MemorySpanRound
import com.orthophonie.app.domain.model.MemorySpanSessionState
import com.orthophonie.app.domain.model.MemorySpanStepType
import com.orthophonie.app.domain.model.PillarId
import com.orthophonie.app.domain.model.SupportModality
import com.orthophonie.app.domain.model.TargetId
import com.orthophonie.app.domain.model.VerificationStatus
import kotlin.random.Random

/**
 * Pure Kotlin state machine for a short visually anchored serial-recall session
 * (`pillar.verbal_working_memory`).
 *
 * The child taps the cards in the order the words were presented. Correct taps are kept after an
 * error, distractors are eliminated once tapped, and repeated errors make the next round easier.
 */
object MemorySpanSessionEngine {
  private val DefaultStepProgression =
    listOf(
      MemorySpanStepType.TWO_ITEMS,
      MemorySpanStepType.TWO_ITEMS,
      MemorySpanStepType.TWO_ITEMS_WITH_DISTRACTOR,
      MemorySpanStepType.TWO_ITEMS_WITH_DISTRACTOR,
      MemorySpanStepType.THREE_ITEMS_WITH_DISTRACTOR,
      MemorySpanStepType.THREE_ITEMS_WITH_DISTRACTOR,
    )

  private val MinWords = MemorySpanStepType.entries.maxOf { it.spanLength + it.distractorCount }

  fun createSession(
    words: List<LexiconWordId>,
    random: Random = Random.Default,
    sessionConfig: SessionConfig = SessionConfig(),
  ): MemorySpanSessionState {
    require(words.size >= MinWords) { "A memory span session needs at least $MinWords words, found ${words.size}." }
    require(sessionConfig.roundCount in 1..words.size) {
      "roundCount must be in 1..${words.size}, found ${sessionConfig.roundCount}."
    }

    val progression = scaleStepProgression(DefaultStepProgression, sessionConfig.roundCount)
    val rounds =
      progression.mapIndexed { index, stepType ->
        val picked = words.shuffled(random).take(stepType.spanLength + stepType.distractorCount)
        MemorySpanRound(
          index = index,
          totalRounds = progression.size,
          stepType = stepType,
          sequence = picked.take(stepType.spanLength),
          options = picked.shuffled(random),
          metadata = metadataFor(stepType),
        )
      }

    return MemorySpanSessionState(rounds = rounds, sessionConfig = sessionConfig)
  }

  fun submitSelection(
    state: MemorySpanSessionState,
    selectedWordId: LexiconWordId,
  ): MemorySpanAnswerResult {
    val round = state.currentRound
    if (round == null || selectedWordId !in round.tappableWordIds) {
      return MemorySpanAnswerResult(state = state, isCorrect = false, wasIgnored = true)
    }

    val isCorrect = selectedWordId == round.sequence[round.placedCount]
    val updatedRound =
      if (isCorrect) {
        round.copy(placedCount = round.placedCount + 1)
      } else {
        // A word that belongs later in the sequence stays available.
        val eliminated = if (selectedWordId in round.sequence) emptySet() else setOf(selectedWordId)
        round.copy(
          eliminatedOptionIds = round.eliminatedOptionIds + eliminated,
          incorrectAttemptCount = round.incorrectAttemptCount + 1,
        )
      }
    val stepDownState =
      when {
        !isCorrect -> state.stepDownState.onError(updatedRound.incorrectAttemptCount)
        updatedRound.isCompleted -> state.stepDownState.onSuccess(firstTry = !updatedRound.hadIncorrectAttempt)
        else -> state.stepDownState
      }

    return MemorySpanAnswerResult(
      state =
        state.copy(
          rounds = state.rounds.map { if (it.index == round.index) updatedRound else it },
          stepDownState = stepDownState,
        ),
      isCorrect = isCorrect,
      wasIgnored = false,
    )
  }

  fun advanceToNextRound(state: MemorySpanSessionState): MemorySpanSessionState {
    val round = state.currentRound?.takeIf { it.isCompleted } ?: return state
    val nextIndex = round.index + 1
    val rounds =
      if (state.stepDownState.isStepDownActive) {
        state.rounds.map { if (it.index == nextIndex) applyStepDown(it) else it }
      } else {
        state.rounds
      }
    return if (nextIndex < rounds.size) {
      state.copy(rounds = rounds, currentRoundIndex = nextIndex)
    } else {
      state.copy(isSessionFinished = true)
    }
  }

  private fun applyStepDown(round: MemorySpanRound): MemorySpanRound {
    val easier = MemorySpanStepType.entries.getOrNull(round.stepType.ordinal - 1) ?: return round
    val sequence = round.sequence.take(easier.spanLength)
    val distractors = round.options.filter { it !in round.sequence }.take(easier.distractorCount)
    return round.copy(
      stepType = easier,
      sequence = sequence,
      options = round.options.filter { it in sequence || it in distractors },
      metadata = metadataFor(easier),
      isStepDownApplied = true,
    )
  }

  private fun metadataFor(stepType: MemorySpanStepType): ExerciseMetadata =
    ExerciseMetadata(
      pillarId = PillarId.VERBAL_WORKING_MEMORY,
      targetId = TargetId.VWM_VISUAL_ANCHORED_SPAN,
      icfDimensions = setOf(IcfDimension.BODY_FUNCTIONS_STRUCTURES),
      interactionTier = InteractionTier.INDEPENDENT_APP_VERIFIABLE,
      primitiveId = InteractionPrimitive.SEQUENCE_ORDERING,
      modalityIds =
        setOf(
          SupportModality.SPOKEN_AUDIO,
          SupportModality.AAC_PICTOGRAM,
          SupportModality.ORTHOGRAPHIC_PRINT,
        ),
      learningPhase = stepType.learningPhase,
      designPrincipleIds =
        setOf(
          DesignPrincipleId.SCAFFOLDING_FADING,
          DesignPrincipleId.VARIABILITY_INTERLEAVING,
          DesignPrincipleId.INFORMATIVE_FEEDBACK,
          DesignPrincipleId.INTRINSIC_MOTIVATION,
          DesignPrincipleId.ACTIVE_DOSAGE,
          DesignPrincipleId.TRANSFER_CO_ENGAGEMENT,
        ),
      calibrationIds =
        setOf(
          CalibrationId.DS_VISUAL_ORTHOGRAPHIC_SCAFFOLDING,
          CalibrationId.DS_GRADUATED_VARIABILITY,
          CalibrationId.DS_SHORT_PREDICTABLE_DOSAGE,
          CalibrationId.DS_SENSORY_COGNITIVE_PACING,
          CalibrationId.DS_SOCIAL_COMPETENCE_MOTIVATION,
          CalibrationId.DS_PARTNER_GENERALIZATION_BRIDGE,
        ),
      sourceRefs = listOf("SRC-BADDELEY-2007", "SRC-LANFRANCHI-2004", "SRC-RCSLT-DSCEN"),
      verificationStatus = VerificationStatus.DRAFT,
      generalizationPromptId = CarryoverPromptId.MEMORY_TWO_THINGS_ERRAND.ontologyId,
      // No spaced re-check of sequences within or across sessions yet.
      knownDesignIssues = setOf(DesignIssue.SHORT_TERM_FLUENCY_TRAP),
    )
}
