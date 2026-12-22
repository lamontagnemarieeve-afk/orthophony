package com.orthophonie.app.domain.usecase

import com.orthophonie.app.domain.model.CharacterGender
import com.orthophonie.app.domain.model.DescriptionCheckResult
import com.orthophonie.app.domain.model.DescriptionSyntaxIssue
import com.orthophonie.app.domain.model.DescriptionTileId
import com.orthophonie.app.domain.model.DescriptionTileRole
import com.orthophonie.app.domain.model.ExerciseMetadata
import com.orthophonie.app.domain.model.GuessWhoCharacter
import com.orthophonie.app.domain.model.GuessWhoDescribeRound
import com.orthophonie.app.domain.model.GuessWhoDescribeSessionState
import com.orthophonie.app.domain.model.GuessWhoDescribeStepType
import com.orthophonie.app.domain.model.GuessWhoDescribeSubmitResult
import com.orthophonie.app.domain.model.HairColor
import com.orthophonie.app.domain.model.IcfDimension
import com.orthophonie.app.domain.model.InteractionTier
import com.orthophonie.app.domain.model.PillarId
import com.orthophonie.app.domain.model.SupportModality
import com.orthophonie.app.domain.model.VerificationStatus
import kotlin.random.Random

/**
 * Pure Kotlin state machine for the expressive tile-built "Who is it?" (*Qui est-ce ?*) session.
 *
 * Combines `primitive.sequence_ordering` (grammatical French tile order) with deterministic
 * uniqueness checking against the round's candidate board.
 */
object GuessWhoDescribeEngine {
  private const val TARGET_ID = "target.expressive_attribute_description"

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

  private val Metadata =
    ExerciseMetadata(
      pillarId = PillarId.MORPHOSYNTAX,
      targetId = TARGET_ID,
      icfDimensions =
        setOf(
          IcfDimension.ACTIVITIES_PARTICIPATION,
          IcfDimension.BODY_FUNCTIONS_STRUCTURES,
        ),
      interactionTier = InteractionTier.INDEPENDENT_APP_VERIFIABLE,
      modalityIds =
        setOf(
          SupportModality.ORTHOGRAPHIC_PRINT,
          SupportModality.AAC_PICTOGRAM,
          SupportModality.SPOKEN_AUDIO,
        ),
      sourceRefs = listOf("SRC-DERBYSHIRE", "SRC-RONDAL-2013", "SRC-BUCKLEY"),
      verificationStatus = VerificationStatus.CLINICALLY_VERIFIED,
    )

  fun createSession(
    characters: List<GuessWhoCharacter>,
    random: Random = Random.Default,
  ): GuessWhoDescribeSessionState {
    require(characters.size >= DefaultStepProgression.size) {
      "A Guess Who describe session needs at least ${DefaultStepProgression.size} characters, found ${characters.size}."
    }

    val targets = characters.shuffled(random).take(DefaultStepProgression.size)
    val totalRounds = targets.size
    val rounds =
      targets.mapIndexed { index, target ->
        val stepType = DefaultStepProgression[index]
        val candidates = pickCandidates(target, stepType, characters, random)
        GuessWhoDescribeRound(
          index = index,
          totalRounds = totalRounds,
          targetCharacter = target,
          candidates = candidates,
          stepType = stepType,
          metadata = Metadata,
        )
      }

    return GuessWhoDescribeSessionState(rounds = rounds)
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

  fun submitDescription(state: GuessWhoDescribeSessionState): GuessWhoDescribeSubmitResult {
    val round = state.currentRound
    if (round == null || round.isCompleted) {
      return GuessWhoDescribeSubmitResult(
        state = state,
        result = DescriptionCheckResult.Empty,
        isUniqueSuccess = false,
        wasIgnored = true,
      )
    }

    val result = evaluateTiles(round.selectedTiles, round.targetCharacter, round.candidates)
    val isUniqueSuccess = result is DescriptionCheckResult.UniqueMatch
    val isFailureAttempt = result !is DescriptionCheckResult.Empty && !isUniqueSuccess

    val updatedState =
      updateCurrentRound(state) {
        it.copy(
          lastCheckResult = result,
          isCompleted = isUniqueSuccess,
          hadIncorrectAttempt = it.hadIncorrectAttempt || isFailureAttempt,
        )
      }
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
    return if (nextIndex >= state.rounds.size) {
      state.copy(isSessionFinished = true)
    } else {
      state.copy(currentRoundIndex = nextIndex)
    }
  }

  /**
   * Validates basic French tile order (`SUBJECT VERB TRAIT (AND TRAIT | NEGATION)*`),
   * verb/trait agreement, contradictions, and uniqueness across [candidates].
   */
  fun evaluateTiles(
    tiles: List<DescriptionTileId>,
    target: GuessWhoCharacter,
    candidates: List<GuessWhoCharacter>,
  ): DescriptionCheckResult {
    if (tiles.isEmpty()) return DescriptionCheckResult.Empty

    val first = tiles[0]
    if (first.role != DescriptionTileRole.SUBJECT) {
      val issue =
        if (tiles.any { it.role == DescriptionTileRole.SUBJECT }) {
          DescriptionSyntaxIssue.WRONG_ORDER
        } else {
          DescriptionSyntaxIssue.MISSING_SUBJECT
        }
      return DescriptionCheckResult.SyntaxProblem(issue)
    }

    if (tiles.size == 1) {
      return DescriptionCheckResult.SyntaxProblem(DescriptionSyntaxIssue.MISSING_VERB)
    }
    val verb = tiles[1]
    if (verb.role != DescriptionTileRole.VERB) {
      val issue =
        if (tiles.drop(1).any { it.role == DescriptionTileRole.VERB }) {
          DescriptionSyntaxIssue.WRONG_ORDER
        } else {
          DescriptionSyntaxIssue.MISSING_VERB
        }
      return DescriptionCheckResult.SyntaxProblem(issue)
    }

    if (tiles.size == 2) {
      return DescriptionCheckResult.SyntaxProblem(DescriptionSyntaxIssue.MISSING_TRAIT)
    }
    val firstTrait = tiles[2]
    if (firstTrait.role != DescriptionTileRole.POSITIVE_TRAIT) {
      return DescriptionCheckResult.SyntaxProblem(DescriptionSyntaxIssue.WRONG_ORDER)
    }

    val traits = mutableListOf(firstTrait)
    var index = 3
    while (index < tiles.size) {
      val token = tiles[index]
      when (token.role) {
        DescriptionTileRole.CONNECTOR -> {
          val next =
            tiles.getOrNull(index + 1)
              ?: return DescriptionCheckResult.SyntaxProblem(DescriptionSyntaxIssue.MISSING_TRAIT)
          if (next.role != DescriptionTileRole.POSITIVE_TRAIT) {
            return DescriptionCheckResult.SyntaxProblem(DescriptionSyntaxIssue.WRONG_ORDER)
          }
          traits += next
          index += 2
        }

        DescriptionTileRole.NEGATION_TRAIT -> {
          traits += token
          index += 1
        }

        else -> {
          return DescriptionCheckResult.SyntaxProblem(DescriptionSyntaxIssue.WRONG_ORDER)
        }
      }
    }

    if (verb == DescriptionTileId.VERB_WEARS &&
      traits.any { it == DescriptionTileId.TRAIT_BLOND_HAIR || it == DescriptionTileId.TRAIT_BROWN_HAIR }
    ) {
      return DescriptionCheckResult.SyntaxProblem(DescriptionSyntaxIssue.VERB_TRAIT_MISMATCH)
    }

    if (traits.size != traits.distinct().size) {
      return DescriptionCheckResult.SyntaxProblem(DescriptionSyntaxIssue.DUPLICATE_TRAIT)
    }

    val traitSet = traits.toSet()
    val hasContradiction =
      (DescriptionTileId.TRAIT_BLOND_HAIR in traitSet && DescriptionTileId.TRAIT_BROWN_HAIR in traitSet) ||
        (DescriptionTileId.TRAIT_GLASSES in traitSet && DescriptionTileId.TRAIT_NO_GLASSES in traitSet) ||
        (DescriptionTileId.TRAIT_HAT in traitSet && DescriptionTileId.TRAIT_NO_HAT in traitSet)
    if (hasContradiction) {
      return DescriptionCheckResult.SyntaxProblem(DescriptionSyntaxIssue.CONTRADICTION)
    }

    val expectedGender =
      if (first == DescriptionTileId.SUBJECT_HE) CharacterGender.MASCULINE else CharacterGender.FEMININE
    val matchingIds =
      candidates
        .filter { candidate -> matchesCharacter(candidate, expectedGender, traitSet) }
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
    random: Random,
  ): List<GuessWhoCharacter> {
    val others = characters.filter { it.id != target.id }
    val selectedDistractors =
      when (stepType) {
        GuessWhoDescribeStepType.SIMPLE_CLAUSE -> pickSimpleClauseDistractors(target, others, random)
        GuessWhoDescribeStepType.COMPOUND_OR_NEGATION -> pickCompoundDistractors(target, others, random)
      }
    return (listOf(target) + selectedDistractors).shuffled(random)
  }

  private fun pickSimpleClauseDistractors(
    target: GuessWhoCharacter,
    others: List<GuessWhoCharacter>,
    random: Random,
  ): List<GuessWhoCharacter> {
    val simpleClues = simplePositiveCluesFor(target)
    val pairs =
      buildList {
        for (i in others.indices) {
          for (j in i + 1 until others.size) {
            val pair = listOf(others[i], others[j])
            val board = listOf(target) + pair
            val hasUniqueSimpleClue =
              simpleClues.any { tiles ->
                evaluateTiles(tiles, target, board) is DescriptionCheckResult.UniqueMatch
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
    random: Random,
  ): List<GuessWhoCharacter> {
    val simpleClues = simplePositiveCluesFor(target)
    val triples =
      buildList {
        for (i in others.indices) {
          for (j in i + 1 until others.size) {
            for (k in j + 1 until others.size) {
              val triple = listOf(others[i], others[j], others[k])
              val board = listOf(target) + triple
              val noSimpleClueIsUnique =
                simpleClues.none { tiles ->
                  evaluateTiles(tiles, target, board) is DescriptionCheckResult.UniqueMatch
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

  private fun simplePositiveCluesFor(target: GuessWhoCharacter): List<List<DescriptionTileId>> {
    val subject =
      if (target.gender == CharacterGender.MASCULINE) {
        DescriptionTileId.SUBJECT_HE
      } else {
        DescriptionTileId.SUBJECT_SHE
      }
    val hairTile =
      if (target.hairColor == HairColor.BLOND) {
        DescriptionTileId.TRAIT_BLOND_HAIR
      } else {
        DescriptionTileId.TRAIT_BROWN_HAIR
      }
    return buildList {
      add(listOf(subject, DescriptionTileId.VERB_HAS, hairTile))
      if (target.hasGlasses) add(listOf(subject, DescriptionTileId.VERB_WEARS, DescriptionTileId.TRAIT_GLASSES))
      if (target.hasHat) add(listOf(subject, DescriptionTileId.VERB_WEARS, DescriptionTileId.TRAIT_HAT))
    }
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
