package com.orthophonie.app.domain.usecase

import com.orthophonie.app.domain.model.AccessoryTrait
import com.orthophonie.app.domain.model.CalibrationId
import com.orthophonie.app.domain.model.CarryoverPromptCatalog
import com.orthophonie.app.domain.model.DesignIssue
import com.orthophonie.app.domain.model.DesignPrincipleId
import com.orthophonie.app.domain.model.ExerciseMetadata
import com.orthophonie.app.domain.model.GuessWhoAnswerResult
import com.orthophonie.app.domain.model.GuessWhoCharacter
import com.orthophonie.app.domain.model.GuessWhoCharacterId
import com.orthophonie.app.domain.model.GuessWhoClue
import com.orthophonie.app.domain.model.GuessWhoRound
import com.orthophonie.app.domain.model.GuessWhoRoundPrompt
import com.orthophonie.app.domain.model.GuessWhoSessionState
import com.orthophonie.app.domain.model.GuessWhoStepType
import com.orthophonie.app.domain.model.IcfDimension
import com.orthophonie.app.domain.model.InteractionPrimitive
import com.orthophonie.app.domain.model.InteractionTier
import com.orthophonie.app.domain.model.LearningPhase
import com.orthophonie.app.domain.model.PillarId
import com.orthophonie.app.domain.model.SupportModality
import com.orthophonie.app.domain.model.TargetId
import com.orthophonie.app.domain.model.VerificationStatus
import kotlin.random.Random

/**
 * Pure Kotlin state machine for a configurable receptive "Who is it?" (*Qui est-ce ?*) session.
 *
 * Progresses from 1 to 3 Information-Carrying Words (ICWs) with controlled near-miss distractors,
 * non-punitive errorless elimination, and temporary 1-ICW step-down fallback on repeated errors.
 */
object GuessWhoSessionEngine {
  private val DefaultStepProgression =
    listOf(
      GuessWhoStepType.ONE_TRAIT,
      GuessWhoStepType.ONE_TRAIT,
      GuessWhoStepType.TWO_TRAITS,
      GuessWhoStepType.TWO_TRAITS,
      GuessWhoStepType.THREE_TRAITS_WITH_NEGATION,
      GuessWhoStepType.THREE_TRAITS_WITH_NEGATION,
    )

  private val MorphosyntaxIcfDimensions =
    setOf(
      IcfDimension.ACTIVITIES_PARTICIPATION,
      IcfDimension.BODY_FUNCTIONS_STRUCTURES,
    )

  private val MorphosyntaxModalities =
    setOf(
      SupportModality.SPOKEN_AUDIO,
      SupportModality.ORTHOGRAPHIC_PRINT,
      SupportModality.AAC_PICTOGRAM,
    )

  private val MorphosyntaxSourceRefs =
    listOf("SRC-DERBYSHIRE", "SRC-RONDAL-2013", "SRC-BUCKLEY")

  private val MorphosyntaxDesignPrinciples =
    setOf(
      DesignPrincipleId.SCAFFOLDING_FADING,
      DesignPrincipleId.INFORMATIVE_FEEDBACK,
      DesignPrincipleId.INTRINSIC_MOTIVATION,
      DesignPrincipleId.ACTIVE_DOSAGE,
      DesignPrincipleId.TRANSFER_CO_ENGAGEMENT,
    )

  private val MorphosyntaxCalibrations =
    setOf(
      CalibrationId.DS_VISUAL_ORTHOGRAPHIC_SCAFFOLDING,
      CalibrationId.DS_SHORT_PREDICTABLE_DOSAGE,
      CalibrationId.DS_SENSORY_COGNITIVE_PACING,
      CalibrationId.DS_SOCIAL_COMPETENCE_MOTIVATION,
      CalibrationId.DS_PARTNER_GENERALIZATION_BRIDGE,
    )

  private val BaseDesignIssues =
    setOf(
      DesignIssue.SHORT_TERM_FLUENCY_TRAP,
      DesignIssue.FIXED_STIMULI_NO_VARIABILITY,
      DesignIssue.UNINFORMATIVE_FEEDBACK,
      // Clues render text + TTS without attribute pictograms.
      DesignIssue.MISSING_DECLARED_MODALITY,
    )

  private fun metadataFor(stepType: GuessWhoStepType): ExerciseMetadata =
    ExerciseMetadata(
      pillarId = PillarId.MORPHOSYNTAX,
      targetId = TargetId.RECEPTIVE_ATTRIBUTE_IDENTIFICATION,
      icfDimensions = MorphosyntaxIcfDimensions,
      interactionTier = InteractionTier.INDEPENDENT_APP_VERIFIABLE,
      primitiveId = InteractionPrimitive.RECEPTIVE_CHOICE,
      modalityIds = MorphosyntaxModalities,
      learningPhase = LearningPhase.ACQUISITION,
      designPrincipleIds = MorphosyntaxDesignPrinciples,
      calibrationIds = MorphosyntaxCalibrations,
      sourceRefs = MorphosyntaxSourceRefs,
      verificationStatus = VerificationStatus.CLINICALLY_VERIFIED,
      generalizationPromptId = CarryoverPromptCatalog.forGuessWhoReceptive(stepType).ontologyId,
      knownDesignIssues = BaseDesignIssues,
    )

  fun createSession(
    characters: List<GuessWhoCharacter>,
    random: Random = Random.Default,
    sessionConfig: SessionConfig = SessionConfig(),
  ): GuessWhoSessionState {
    require(characters.size >= sessionConfig.roundCount) {
      "A Guess Who session needs at least ${sessionConfig.roundCount} characters, found ${characters.size}."
    }

    val progression = scaleStepProgression(DefaultStepProgression, sessionConfig.roundCount)
    val targets = characters.shuffled(random).take(sessionConfig.roundCount)
    val totalRounds = targets.size
    val rounds =
      targets.mapIndexed { index, target ->
        val stepType = progression[index]
        val mainRound =
          buildRound(
            index = index,
            totalRounds = totalRounds,
            target = target,
            stepType = stepType,
            characters = characters,
            random = random,
          )
        val fallbackRound =
          stepDownStepType(stepType)?.let { fallbackStepType ->
            buildRound(
              index = index,
              totalRounds = totalRounds,
              target = target,
              stepType = fallbackStepType,
              characters = characters,
              random = random,
            )
          }
        mainRound.copy(fallbackRound = fallbackRound)
      }

    return GuessWhoSessionState(
      rounds = rounds,
      sessionConfig = sessionConfig,
      stepDownState = StepDownState(errorThreshold = sessionConfig.stepDownErrorThreshold),
    )
  }

  fun submitAnswer(
    state: GuessWhoSessionState,
    selectedCharacterId: GuessWhoCharacterId,
  ): GuessWhoAnswerResult {
    val round = state.currentRound
    if (round == null || round.isCompleted || selectedCharacterId in round.eliminatedCharacterIds) {
      return GuessWhoAnswerResult(state = state, isCorrect = false, wasIgnored = true)
    }

    val isValidOption = round.options.any { it.id == selectedCharacterId }
    if (!isValidOption) {
      return GuessWhoAnswerResult(state = state, isCorrect = false, wasIgnored = true)
    }

    val isCorrect = selectedCharacterId == round.prompt.targetCharacter.id
    val updatedRound =
      if (isCorrect) {
        round.copy(isCompleted = true)
      } else {
        round.copy(
          eliminatedCharacterIds = round.eliminatedCharacterIds + selectedCharacterId,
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
    return GuessWhoAnswerResult(
      state = state.copy(rounds = updatedRounds, stepDownState = updatedStepDownState),
      isCorrect = isCorrect,
      wasIgnored = false,
    )
  }

  fun advanceToNextRound(state: GuessWhoSessionState): GuessWhoSessionState {
    val round = state.currentRound ?: return state
    if (!round.isCompleted) return state

    val nextIndex = state.currentRoundIndex + 1
    if (nextIndex >= state.rounds.size) {
      return state.copy(isSessionFinished = true)
    }

    val updatedRounds =
      if (state.stepDownState.isStepDownActive) {
        state.rounds.mapIndexed { index, existing ->
          val fallback = existing.fallbackRound
          if (index == nextIndex && fallback != null) {
            fallback.copy(isStepDownApplied = true)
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

  private fun stepDownStepType(stepType: GuessWhoStepType): GuessWhoStepType? =
    when (stepType) {
      GuessWhoStepType.THREE_TRAITS_WITH_NEGATION -> GuessWhoStepType.TWO_TRAITS
      GuessWhoStepType.TWO_TRAITS -> GuessWhoStepType.ONE_TRAIT
      GuessWhoStepType.ONE_TRAIT -> null
    }

  private fun buildRound(
    index: Int,
    totalRounds: Int,
    target: GuessWhoCharacter,
    stepType: GuessWhoStepType,
    characters: List<GuessWhoCharacter>,
    random: Random,
  ): GuessWhoRound {
    val distractorCount = stepType.optionCount - 1
    val clue = pickClueFor(target, stepType, characters, distractorCount, random)
    val distractors = pickNearMissDistractors(target, clue, characters, distractorCount, random)
    val options = (listOf(target) + distractors).shuffled(random)
    return GuessWhoRound(
      index = index,
      totalRounds = totalRounds,
      prompt =
        GuessWhoRoundPrompt(
          targetCharacter = target,
          stepType = stepType,
          clue = clue,
          metadata = metadataFor(stepType),
        ),
      options = options,
    )
  }

  private fun pickClueFor(
    target: GuessWhoCharacter,
    stepType: GuessWhoStepType,
    characters: List<GuessWhoCharacter>,
    distractorCount: Int,
    random: Random,
  ): GuessWhoClue {
    val candidates =
      when (stepType) {
        GuessWhoStepType.ONE_TRAIT -> {
          buildList<GuessWhoClue> {
            add(GuessWhoClue.SingleHairColor(target.hairColor))
            if (target.hasGlasses) add(GuessWhoClue.HasGlasses)
            if (target.hasHat) add(GuessWhoClue.HasHat)
          }
        }

        GuessWhoStepType.TWO_TRAITS -> {
          buildList<GuessWhoClue> {
            add(GuessWhoClue.GenderAndHair(target.gender, target.hairColor))
            if (target.hasGlasses) add(GuessWhoClue.GenderAndAccessory(target.gender, AccessoryTrait.GLASSES))
            if (target.hasHat) add(GuessWhoClue.GenderAndAccessory(target.gender, AccessoryTrait.HAT))
          }
        }

        GuessWhoStepType.THREE_TRAITS_WITH_NEGATION -> {
          listOf(
            GuessWhoClue.GenderAndAccessories(
              gender = target.gender,
              hasGlasses = target.hasGlasses,
              hasHat = target.hasHat,
            ),
          )
        }
      }

    val validClues =
      candidates.filter { clue ->
        clue.matches(target) &&
          characters.count { candidate -> candidate.id != target.id && !clue.matches(candidate) } >=
          distractorCount
      }
    require(validClues.isNotEmpty()) {
      "No unambiguous clue available for ${target.id} at step $stepType."
    }
    return validClues.random(random)
  }

  private fun pickNearMissDistractors(
    target: GuessWhoCharacter,
    clue: GuessWhoClue,
    characters: List<GuessWhoCharacter>,
    distractorCount: Int,
    random: Random,
  ): List<GuessWhoCharacter> {
    val nonMatching =
      characters
        .filter { it.id != target.id && !clue.matches(it) }
        .shuffled(random)
        .sortedByDescending { clue.matchedTraitCount(it) }
    return nonMatching.take(distractorCount)
  }
}
