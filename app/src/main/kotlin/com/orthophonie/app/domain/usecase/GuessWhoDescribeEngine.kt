package com.orthophonie.app.domain.usecase

import com.orthophonie.app.domain.model.CalibrationId
import com.orthophonie.app.domain.model.CarryoverPromptCatalog
import com.orthophonie.app.domain.model.CharacterGender
import com.orthophonie.app.domain.model.DescriptionCheckResult
import com.orthophonie.app.domain.model.DescriptionTileId
import com.orthophonie.app.domain.model.DesignIssue
import com.orthophonie.app.domain.model.DesignPrincipleId
import com.orthophonie.app.domain.model.ExerciseMetadata
import com.orthophonie.app.domain.model.GuessWhoCharacter
import com.orthophonie.app.domain.model.GuessWhoDescribeRound
import com.orthophonie.app.domain.model.GuessWhoDescribeSessionState
import com.orthophonie.app.domain.model.GuessWhoDescribeStepType
import com.orthophonie.app.domain.model.GuessWhoDescribeSubmitResult
import com.orthophonie.app.domain.model.HairColor
import com.orthophonie.app.domain.model.IcfDimension
import com.orthophonie.app.domain.model.InteractionPrimitive
import com.orthophonie.app.domain.model.InteractionTier
import com.orthophonie.app.domain.model.LearningPhase
import com.orthophonie.app.domain.model.PillarId
import com.orthophonie.app.domain.model.SupportModality
import com.orthophonie.app.domain.model.TargetId
import com.orthophonie.app.domain.model.VerificationStatus
import com.orthophonie.app.domain.morphosyntax.DescriptionGrammar
import com.orthophonie.app.domain.morphosyntax.DescriptionGrammarResult
import com.orthophonie.app.domain.morphosyntax.MorphosyntaxLanguagePack
import com.orthophonie.app.domain.morphosyntax.MorphosyntaxLanguageRegistry
import kotlin.random.Random

/**
 * Pure Kotlin state machine for the expressive tile-built "Who is it?" (*Qui est-ce ?*) session.
 *
 * Open/Closed with respect to language: delegates clause validation and minimal clue generation
 * to the active [MorphosyntaxLanguagePack]'s [DescriptionGrammar], while enforcing language-neutral
 * candidate uniqueness checking.
 */
object GuessWhoDescribeEngine {
  const val MAX_SELECTED_TILES = 8

  private val DefaultStepProgression =
    listOf(
      GuessWhoDescribeStepType.SIMPLE_CLAUSE,
      GuessWhoDescribeStepType.SIMPLE_CLAUSE,
      GuessWhoDescribeStepType.COMPOUND_OR_NEGATION,
      GuessWhoDescribeStepType.COMPOUND_OR_NEGATION,
      GuessWhoDescribeStepType.COMPOUND_OR_NEGATION,
      GuessWhoDescribeStepType.COMPOUND_OR_NEGATION,
    )

  private val DescribeDesignPrinciples =
    setOf(
      DesignPrincipleId.SCAFFOLDING_FADING,
      DesignPrincipleId.INFORMATIVE_FEEDBACK,
      DesignPrincipleId.INTRINSIC_MOTIVATION,
      DesignPrincipleId.ACTIVE_DOSAGE,
      DesignPrincipleId.TRANSFER_CO_ENGAGEMENT,
    )

  private val DescribeCalibrations =
    setOf(
      CalibrationId.DS_VISUAL_ORTHOGRAPHIC_SCAFFOLDING,
      CalibrationId.DS_CLEAR_AUDIO_VISUAL_FEEDBACK,
      CalibrationId.DS_SHORT_PREDICTABLE_DOSAGE,
      CalibrationId.DS_SOCIAL_COMPETENCE_MOTIVATION,
      CalibrationId.DS_PARTNER_GENERALIZATION_BRIDGE,
    )

  private val BaseDesignIssues =
    setOf(
      DesignIssue.FIXED_STIMULI_NO_VARIABILITY,
      DesignIssue.SENSORY_CLUTTER,
    )

  private fun metadataFor(stepType: GuessWhoDescribeStepType): ExerciseMetadata =
    ExerciseMetadata(
      pillarId = PillarId.MORPHOSYNTAX,
      targetId = TargetId.EXPRESSIVE_ATTRIBUTE_DESCRIPTION,
      icfDimensions =
        setOf(
          IcfDimension.ACTIVITIES_PARTICIPATION,
          IcfDimension.BODY_FUNCTIONS_STRUCTURES,
        ),
      interactionTier = InteractionTier.INDEPENDENT_APP_VERIFIABLE,
      primitiveId = InteractionPrimitive.SEQUENCE_ORDERING,
      modalityIds =
        setOf(
          SupportModality.ORTHOGRAPHIC_PRINT,
          SupportModality.AAC_PICTOGRAM,
          SupportModality.SPOKEN_AUDIO,
        ),
      learningPhase = LearningPhase.CONSOLIDATION,
      designPrincipleIds = DescribeDesignPrinciples,
      calibrationIds = DescribeCalibrations,
      sourceRefs = listOf("SRC-DERBYSHIRE", "SRC-RONDAL-2013", "SRC-BUCKLEY"),
      verificationStatus = VerificationStatus.CLINICALLY_VERIFIED,
      generalizationPromptId = CarryoverPromptCatalog.forGuessWhoDescribe(stepType).ontologyId,
      knownDesignIssues = BaseDesignIssues,
    )

  fun createSession(
    characters: List<GuessWhoCharacter>,
    random: Random = Random.Default,
    languagePack: MorphosyntaxLanguagePack = MorphosyntaxLanguageRegistry.resolve(),
    sessionConfig: SessionConfig = SessionConfig(),
  ): GuessWhoDescribeSessionState {
    require(characters.size >= sessionConfig.roundCount) {
      "A Guess Who describe session needs at least ${sessionConfig.roundCount} characters, found ${characters.size}."
    }

    val grammar = languagePack.descriptionGrammar
    val progression = scaleStepProgression(DefaultStepProgression, sessionConfig.roundCount)
    val targets = characters.shuffled(random).take(sessionConfig.roundCount)
    val totalRounds = targets.size
    val rounds =
      targets.mapIndexed { index, target ->
        val stepType = progression[index]
        val candidates = pickCandidates(target, stepType, characters, grammar, random)
        val metadata = metadataFor(stepType)
        val policy = LearningPhasePolicy.forPhase(sessionConfig.learningPhase ?: metadata.learningPhase)
        GuessWhoDescribeRound(
          index = index,
          totalRounds = totalRounds,
          targetCharacter = target,
          candidates = candidates,
          stepType = stepType,
          metadata = metadata,
          isStarterModelVisible = policy.showStarterModelOnArrival,
        )
      }

    return GuessWhoDescribeSessionState(
      rounds = rounds,
      looks = pickLooks(characters, random),
      languageCode = languagePack.languageCode,
      sessionConfig = sessionConfig,
      stepDownState = StepDownState(errorThreshold = sessionConfig.stepDownErrorThreshold),
    )
  }

  fun appendTile(
    state: GuessWhoDescribeSessionState,
    tileId: DescriptionTileId,
  ): GuessWhoDescribeSessionState {
    val round = state.currentRound ?: return state
    if (round.isCompleted || round.selectedTiles.size >= MAX_SELECTED_TILES) return state
    return updateCurrentRound(state) {
      it.copy(
        selectedTiles = it.selectedTiles + tileId,
        lastCheckResult = null,
      )
    }
  }

  fun removeTileAt(
    state: GuessWhoDescribeSessionState,
    index: Int,
  ): GuessWhoDescribeSessionState {
    val round = state.currentRound ?: return state
    if (round.isCompleted || index !in round.selectedTiles.indices) return state
    return updateCurrentRound(state) {
      it.copy(
        selectedTiles = it.selectedTiles.filterIndexed { i, _ -> i != index },
        lastCheckResult = null,
      )
    }
  }

  fun clearTiles(state: GuessWhoDescribeSessionState): GuessWhoDescribeSessionState {
    val round = state.currentRound ?: return state
    if (round.isCompleted || round.selectedTiles.isEmpty()) return state
    return updateCurrentRound(state) {
      it.copy(
        selectedTiles = emptyList(),
        lastCheckResult = null,
      )
    }
  }

  fun showStarterModel(state: GuessWhoDescribeSessionState): GuessWhoDescribeSessionState {
    val round = state.currentRound
    if (round == null || round.isCompleted) return state
    return updateCurrentRound(state) {
      it.copy(isStarterModelVisible = true)
    }
  }

  fun applyStarterModel(
    state: GuessWhoDescribeSessionState,
    languagePack: MorphosyntaxLanguagePack = MorphosyntaxLanguageRegistry.resolve(state.languageCode),
  ): GuessWhoDescribeSessionState {
    val round = state.currentRound?.takeUnless { it.isCompleted }
    val starterTiles =
      round?.let { languagePack.descriptionGrammar.starterModelFor(it.targetCharacter) }.orEmpty()
    if (starterTiles.isEmpty()) return state
    return updateCurrentRound(state) {
      it.copy(
        selectedTiles = starterTiles,
        lastCheckResult = null,
        isStarterModelVisible = true,
      )
    }
  }

  fun submitDescription(
    state: GuessWhoDescribeSessionState,
    languagePack: MorphosyntaxLanguagePack = MorphosyntaxLanguageRegistry.resolve(state.languageCode),
  ): GuessWhoDescribeSubmitResult {
    val round = state.currentRound
    if (round == null || round.isCompleted) {
      return GuessWhoDescribeSubmitResult(
        state = state,
        result = DescriptionCheckResult.Empty,
        isUniqueSuccess = false,
        wasIgnored = true,
      )
    }

    val result =
      evaluateTiles(
        tiles = round.selectedTiles,
        target = round.targetCharacter,
        candidates = round.candidates,
        grammar = languagePack.descriptionGrammar,
      )
    val isUniqueSuccess = result is DescriptionCheckResult.UniqueMatch
    val isFailureAttempt = result !is DescriptionCheckResult.Empty && !isUniqueSuccess
    val nextIncorrectCount = if (isFailureAttempt) round.incorrectAttemptCount + 1 else round.incorrectAttemptCount
    val nextStepDownState =
      when {
        isUniqueSuccess -> state.stepDownState.onSuccess(firstTry = !round.hadIncorrectAttempt)
        isFailureAttempt -> state.stepDownState.onError(nextIncorrectCount)
        else -> state.stepDownState
      }

    val updatedState =
      updateCurrentRound(state) {
        it.copy(
          lastCheckResult = result,
          isCompleted = isUniqueSuccess,
          hadIncorrectAttempt = it.hadIncorrectAttempt || isFailureAttempt,
          incorrectAttemptCount = nextIncorrectCount,
          isStarterModelVisible =
            it.isStarterModelVisible || (isFailureAttempt && nextStepDownState.isStepDownActive),
        )
      }.copy(stepDownState = nextStepDownState)
    return GuessWhoDescribeSubmitResult(
      state = updatedState,
      result = result,
      isUniqueSuccess = isUniqueSuccess,
      wasIgnored = false,
    )
  }

  fun advanceToNextRound(state: GuessWhoDescribeSessionState): GuessWhoDescribeSessionState {
    val round = state.currentRound ?: return state
    if (!round.isCompleted) return state

    val nextIndex = state.currentRoundIndex + 1
    if (nextIndex >= state.rounds.size) {
      return state.copy(isSessionFinished = true)
    }

    val updatedRounds =
      if (state.stepDownState.isStepDownActive) {
        state.rounds.mapIndexed { index, existing ->
          if (index == nextIndex) {
            existing.copy(
              isStarterModelVisible = true,
              isStepDownApplied = true,
            )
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

  /**
   * Validates tile order and semantics via [grammar], then checks uniqueness across [candidates].
   */
  fun evaluateTiles(
    tiles: List<DescriptionTileId>,
    target: GuessWhoCharacter,
    candidates: List<GuessWhoCharacter>,
    grammar: DescriptionGrammar = MorphosyntaxLanguageRegistry.resolve().descriptionGrammar,
  ): DescriptionCheckResult {
    if (tiles.isEmpty()) return DescriptionCheckResult.Empty

    val parsed =
      when (val validation = grammar.validate(tiles)) {
        is DescriptionGrammarResult.SyntaxProblem -> return DescriptionCheckResult.SyntaxProblem(validation.issue)
        is DescriptionGrammarResult.Valid -> validation
      }

    val matchingIds =
      candidates
        .filter { candidate -> matchesCharacter(candidate, parsed.gender, parsed.traits) }
        .map { it.id }
        .toSet()

    return when {
      target.id !in matchingIds -> DescriptionCheckResult.DoesNotMatchTarget(matchingIds)
      matchingIds.size > 1 -> DescriptionCheckResult.Ambiguous(matchingIds)
      else -> DescriptionCheckResult.UniqueMatch(target.id)
    }
  }

  private fun matchesCharacter(
    character: GuessWhoCharacter,
    expectedGender: CharacterGender,
    traits: Set<DescriptionTileId>,
  ): Boolean {
    if (character.gender != expectedGender) return false
    return traits.all { trait ->
      when (trait) {
        DescriptionTileId.TRAIT_BLOND_HAIR -> character.hairColor == HairColor.BLOND
        DescriptionTileId.TRAIT_BROWN_HAIR -> character.hairColor == HairColor.BROWN
        DescriptionTileId.TRAIT_GLASSES -> character.hasGlasses
        DescriptionTileId.TRAIT_HAT -> character.hasHat
        DescriptionTileId.TRAIT_NO_GLASSES -> !character.hasGlasses
        DescriptionTileId.TRAIT_NO_HAT -> !character.hasHat
        else -> true
      }
    }
  }

  private fun pickCandidates(
    target: GuessWhoCharacter,
    stepType: GuessWhoDescribeStepType,
    characters: List<GuessWhoCharacter>,
    grammar: DescriptionGrammar,
    random: Random,
  ): List<GuessWhoCharacter> {
    val others = characters.filter { it.id != target.id }
    val selectedDistractors =
      when (stepType) {
        GuessWhoDescribeStepType.SIMPLE_CLAUSE -> pickSimpleClauseDistractors(target, others, grammar, random)
        GuessWhoDescribeStepType.COMPOUND_OR_NEGATION -> pickCompoundDistractors(target, others, grammar, random)
      }
    return (listOf(target) + selectedDistractors).shuffled(random)
  }

  private fun pickSimpleClauseDistractors(
    target: GuessWhoCharacter,
    others: List<GuessWhoCharacter>,
    grammar: DescriptionGrammar,
    random: Random,
  ): List<GuessWhoCharacter> {
    val simpleClues = grammar.simplePositiveCluesFor(target)
    val pairs =
      buildList {
        for (i in others.indices) {
          for (j in i + 1 until others.size) {
            val pair = listOf(others[i], others[j])
            val board = listOf(target) + pair
            val hasUniqueSimpleClue =
              simpleClues.any { tiles ->
                evaluateTiles(tiles, target, board, grammar) is DescriptionCheckResult.UniqueMatch
              }
            if (hasUniqueSimpleClue && pair.any { it.gender == target.gender }) {
              add(pair)
            }
          }
        }
      }
    require(pairs.isNotEmpty()) {
      "No valid simple-clause candidate board for ${target.id}."
    }
    return pairs.random(random)
  }

  private fun pickCompoundDistractors(
    target: GuessWhoCharacter,
    others: List<GuessWhoCharacter>,
    grammar: DescriptionGrammar,
    random: Random,
  ): List<GuessWhoCharacter> {
    val simpleClues = grammar.simplePositiveCluesFor(target)
    val triples =
      buildList {
        for (i in others.indices) {
          for (j in i + 1 until others.size) {
            for (k in j + 1 until others.size) {
              val triple = listOf(others[i], others[j], others[k])
              val board = listOf(target) + triple
              val noSimpleClueIsUnique =
                simpleClues.none { tiles ->
                  evaluateTiles(tiles, target, board, grammar) is DescriptionCheckResult.UniqueMatch
                }
              if (noSimpleClueIsUnique) {
                add(triple)
              }
            }
          }
        }
      }
    require(triples.isNotEmpty()) {
      "No valid compound/negation candidate board for ${target.id}."
    }
    return triples.random(random)
  }

  private fun updateCurrentRound(
    state: GuessWhoDescribeSessionState,
    transform: (GuessWhoDescribeRound) -> GuessWhoDescribeRound,
  ): GuessWhoDescribeSessionState {
    val updatedRounds =
      state.rounds.mapIndexed { index, round ->
        if (index == state.currentRoundIndex) transform(round) else round
      }
    return state.copy(rounds = updatedRounds)
  }
}
