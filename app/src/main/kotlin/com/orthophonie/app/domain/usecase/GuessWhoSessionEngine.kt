package com.orthophonie.app.domain.usecase

import com.orthophonie.app.domain.model.AccessoryTrait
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
import com.orthophonie.app.domain.model.InteractionTier
import com.orthophonie.app.domain.model.PillarId
import com.orthophonie.app.domain.model.SupportModality
import com.orthophonie.app.domain.model.VerificationStatus
import kotlin.random.Random

/**
 * Pure Kotlin state machine for a 6-round receptive "Who is it?" (*Qui est-ce ?*) session.
 *
 * Progresses from 1 to 3 Information-Carrying Words (ICWs) with controlled near-miss distractors
 * and non-punitive errorless elimination on incorrect taps.
 */
object GuessWhoSessionEngine {
  private const val TARGET_ID = "target.receptive_attribute_identification"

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

  private val Metadata =
    ExerciseMetadata(
      pillarId = PillarId.MORPHOSYNTAX,
      targetId = TARGET_ID,
      icfDimensions = MorphosyntaxIcfDimensions,
      interactionTier = InteractionTier.INDEPENDENT_APP_VERIFIABLE,
      modalityIds = MorphosyntaxModalities,
      sourceRefs = MorphosyntaxSourceRefs,
      verificationStatus = VerificationStatus.CLINICALLY_VERIFIED,
    )

  fun createSession(
    characters: List<GuessWhoCharacter>,
    random: Random = Random.Default,
  ): GuessWhoSessionState {
    require(characters.size >= DefaultStepProgression.size) {
      "A Guess Who session needs at least ${DefaultStepProgression.size} characters, found ${characters.size}."
    }

    val targets = characters.shuffled(random).take(DefaultStepProgression.size)
    val totalRounds = targets.size
    val rounds =
      targets.mapIndexed { index, target ->
        val stepType = DefaultStepProgression[index]
        val distractorCount = stepType.optionCount - 1
        val clue = pickClueFor(target, stepType, characters, distractorCount, random)
        val distractors = pickNearMissDistractors(target, clue, characters, distractorCount, random)
        val options = (listOf(target) + distractors).shuffled(random)

        GuessWhoRound(
          index = index,
          totalRounds = totalRounds,
          prompt =
            GuessWhoRoundPrompt(
              targetCharacter = target,
              stepType = stepType,
              clue = clue,
              metadata = Metadata,
            ),
          options = options,
        )
      }

    return GuessWhoSessionState(rounds = rounds)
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
        )
      }

    val updatedRounds =
      state.rounds.mapIndexed { index, existing ->
        if (index == state.currentRoundIndex) updatedRound else existing
      }
    return GuessWhoAnswerResult(
      state = state.copy(rounds = updatedRounds),
      isCorrect = isCorrect,
      wasIgnored = false,
    )
  }

  fun advanceToNextRound(state: GuessWhoSessionState): GuessWhoSessionState {
    val round = state.currentRound ?: return state
    if (!round.isCompleted) return state

    val nextIndex = state.currentRoundIndex + 1
    return if (nextIndex >= state.rounds.size) {
      state.copy(isSessionFinished = true)
    } else {
      state.copy(currentRoundIndex = nextIndex)
    }
  }

  private fun
    pickClueFor(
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
