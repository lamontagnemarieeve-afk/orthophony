package com.orthophonie.app.domain.usecase

import com.orthophonie.app.data.guesswho.BuiltInGuessWhoCatalog
import com.orthophonie.app.data.lexicon.BuiltInLexiconCatalog
import com.orthophonie.app.domain.model.CharacterGender
import com.orthophonie.app.domain.model.DescriptionCheckResult
import com.orthophonie.app.domain.model.DescriptionTileId
import com.orthophonie.app.domain.model.DesignIssue
import com.orthophonie.app.domain.model.ExerciseMetadata
import com.orthophonie.app.domain.model.GuessWhoCharacter
import com.orthophonie.app.domain.model.GuessWhoDescribeSessionState
import com.orthophonie.app.domain.model.GuessWhoSessionState
import com.orthophonie.app.domain.model.HairColor
import com.orthophonie.app.domain.model.LearningPhase
import com.orthophonie.app.domain.model.LexiconSessionState
import com.orthophonie.app.domain.model.LexiconThemeId
import com.orthophonie.app.domain.model.LexiconWordId
import com.orthophonie.app.domain.model.MemorySpanSessionState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class ExerciseEngineConformanceTest {
  private val engines: List<EngineAdapter<*>> =
    listOf(
      lexiconAdapter(),
      guessWhoReceptiveAdapter(),
      guessWhoDescribeAdapter(),
      memorySpanAdapter(),
    )

  @Test
  fun allActiveEngines_supportAvailableRoundCountsAndRejectInvalidBounds() {
    engines.forEach { verifyRoundCountsAndBounds(it) }
  }

  private fun <S> verifyRoundCountsAndBounds(adapter: EngineAdapter<S>) {
    AVAILABLE_ROUND_COUNTS.forEach { roundCount ->
      val session = adapter.create(SessionConfig(roundCount = roundCount), Random(42))
      assertEquals(
        "${adapter.name}: expected $roundCount rounds",
        roundCount,
        adapter.roundCount(session),
      )
      assertEquals(roundCount, adapter.sessionConfig(session).roundCount)
      assertEquals(
        adapter.sessionConfig(session).stepDownErrorThreshold,
        adapter.stepDownState(session).errorThreshold,
      )
      assertFalse(adapter.stepDownState(session).isStepDownActive)
    }

    assertThrows(IllegalArgumentException::class.java) {
      adapter.create(SessionConfig(roundCount = adapter.maxValidRoundCount + 1), Random(42))
    }
    assertThrows(IllegalArgumentException::class.java) {
      adapter.create(SessionConfig(roundCount = 0), Random(42))
    }
  }

  @Test
  fun allActiveEngines_keepStepDownOnInEveryLearningPhase() {
    LearningPhase.entries.forEach { phase ->
      engines.forEach { verifyStepDownAndRecovery(it, phase) }
    }
  }

  @Test
  fun allActiveEngines_triggerStepDownStayActiveWhenAssistedAndRecoverOnFirstTryWin() {
    engines.forEach { verifyStepDownAndRecovery(it) }
  }

  private fun <S> verifyStepDownAndRecovery(
    adapter: EngineAdapter<S>,
    phase: LearningPhase? = null,
  ) {
    val config = SessionConfig(roundCount = 6, stepDownErrorThreshold = 2, learningPhase = phase)
    var session = adapter.create(config, Random(1234))

    // Trigger step-down on a round whose successor supports a step-down fallback.
    val triggerRoundIndex = adapter.stepDownTriggerRoundIndex
    repeat(triggerRoundIndex) {
      session = adapter.completeCurrentRound(session)
      session = adapter.advance(session)
    }
    assertFalse(
      "${adapter.name}: step-down should start inactive",
      adapter.stepDownState(session).isStepDownActive,
    )

    // First error stays below threshold (2).
    session = adapter.submitWrongAttempt(session)
    assertEquals(1, adapter.currentIncorrectAttemptCount(session))
    assertFalse(
      "${adapter.name}: 1 error should not trigger step-down at threshold 2",
      adapter.stepDownState(session).isStepDownActive,
    )

    // Second error activates step-down.
    session = adapter.submitWrongAttempt(session)
    assertEquals(2, adapter.currentIncorrectAttemptCount(session))
    assertTrue(
      "${adapter.name}: 2 errors should trigger step-down at threshold 2",
      adapter.stepDownState(session).isStepDownActive,
    )

    // Assisted completion keeps step-down active.
    session = adapter.completeCurrentRound(session)
    assertTrue(
      "${adapter.name}: assisted win must keep step-down active",
      adapter.stepDownState(session).isStepDownActive,
    )

    // Next round receives the temporary fallback.
    session = adapter.advance(session)
    assertTrue(
      "${adapter.name}: next round must have isStepDownApplied = true",
      adapter.currentIsStepDownApplied(session),
    )

    // One clean first-try win clears step-down.
    session = adapter.completeCurrentRound(session)
    assertFalse(
      "${adapter.name}: clean first-try win must clear step-down",
      adapter.stepDownState(session).isStepDownActive,
    )

    // Following round runs normally without step-down fallback.
    session = adapter.advance(session)
    assertFalse(
      "${adapter.name}: round after recovery must have isStepDownApplied = false",
      adapter.currentIsStepDownApplied(session),
    )
  }

  @Test
  fun allActiveEngines_learningPhaseChangesScaffoldingOnly() {
    engines.forEach { verifyPhaseChangesScaffoldingOnly(it) }
  }

  private fun <S> verifyPhaseChangesScaffoldingOnly(adapter: EngineAdapter<S>) {
    val default = adapter.create(SessionConfig(), Random(99))
    LearningPhase.entries.forEach { phase ->
      val phased = adapter.create(SessionConfig(learningPhase = phase), Random(99))
      assertEquals(
        "${adapter.name}: $phase must not change round types, choices or metadata",
        adapter.withoutScaffolding(default),
        adapter.withoutScaffolding(phased),
      )
    }
  }

  @Test
  fun allActiveEngines_clearHardcodedDosageAndNoStepDownFallbackMetadataIssues() {
    engines.forEach { verifyClearedMetadataIssues(it) }
  }

  private fun <S> verifyClearedMetadataIssues(adapter: EngineAdapter<S>) {
    val session = adapter.create(SessionConfig(), Random(7))
    adapter.allMetadata(session).forEach { metadata ->
      assertFalse(
        "${adapter.name}: HARDCODED_DOSAGE must be removed",
        DesignIssue.HARDCODED_DOSAGE in metadata.knownDesignIssues,
      )
      assertFalse(
        "${adapter.name}: NO_STEP_DOWN_FALLBACK must be removed",
        DesignIssue.NO_STEP_DOWN_FALLBACK in metadata.knownDesignIssues,
      )
    }
  }

  private interface EngineAdapter<S> {
    val name: String
    val maxValidRoundCount: Int
    val stepDownTriggerRoundIndex: Int

    fun create(
      config: SessionConfig,
      random: Random,
    ): S

    fun roundCount(state: S): Int

    fun sessionConfig(state: S): SessionConfig

    fun stepDownState(state: S): StepDownState

    fun currentIncorrectAttemptCount(state: S): Int

    fun currentIsStepDownApplied(state: S): Boolean

    fun submitWrongAttempt(state: S): S

    fun completeCurrentRound(state: S): S

    fun advance(state: S): S

    fun allMetadata(state: S): List<ExerciseMetadata>

    /** The session minus the requested phase and whatever the phase is allowed to change. */
    fun withoutScaffolding(state: S): S
  }

  private fun lexiconAdapter(): EngineAdapter<LexiconSessionState> {
    val theme = BuiltInLexiconCatalog.getTheme(LexiconThemeId.HYGIENE)!!
    return object : EngineAdapter<LexiconSessionState> {
      override val name = "LexiconSessionEngine"
      override val maxValidRoundCount = theme.words.size

      // Round 2 is SELECT_PICTURE_FROM_AUDIO_AND_WORD; round 3 is SELECT_PICTURE_FROM_AUDIO (downgrades).
      override val stepDownTriggerRoundIndex = 2

      override fun create(
        config: SessionConfig,
        random: Random,
      ) = LexiconSessionEngine.createSession(theme, random, config)

      override fun roundCount(state: LexiconSessionState) = state.rounds.size

      override fun sessionConfig(state: LexiconSessionState) = state.sessionConfig

      override fun stepDownState(state: LexiconSessionState) = state.stepDownState

      override fun currentIncorrectAttemptCount(state: LexiconSessionState) = state.currentRound!!.incorrectAttemptCount

      override fun currentIsStepDownApplied(state: LexiconSessionState) = state.currentRound!!.isStepDownApplied

      override fun submitWrongAttempt(state: LexiconSessionState): LexiconSessionState {
        val round = state.currentRound!!
        val wrong =
          round.options.first {
            it.wordId != round.prompt.targetWordId && it.wordId !in round.eliminatedOptionIds
          }
        return LexiconSessionEngine.submitAnswer(state, wrong.wordId).state
      }

      override fun completeCurrentRound(state: LexiconSessionState): LexiconSessionState {
        val target = state.currentRound!!.prompt.targetWordId
        return LexiconSessionEngine.submitAnswer(state, target).state
      }

      override fun advance(state: LexiconSessionState) = LexiconSessionEngine.advanceToNextRound(state)

      override fun allMetadata(state: LexiconSessionState) = state.rounds.map { it.prompt.metadata }

      override fun withoutScaffolding(state: LexiconSessionState) =
        state.copy(sessionConfig = state.sessionConfig.copy(learningPhase = null))
    }
  }

  private fun guessWhoReceptiveAdapter(): EngineAdapter<GuessWhoSessionState> {
    val characters = BuiltInGuessWhoCatalog.getCharacters()
    return object : EngineAdapter<GuessWhoSessionState> {
      override val name = "GuessWhoSessionEngine"
      override val maxValidRoundCount = characters.size

      // Round 1 is ONE_TRAIT; round 2 is TWO_TRAITS (has precomputed ONE_TRAIT fallback).
      override val stepDownTriggerRoundIndex = 1

      override fun create(
        config: SessionConfig,
        random: Random,
      ) = GuessWhoSessionEngine.createSession(characters, random, config)

      override fun roundCount(state: GuessWhoSessionState) = state.rounds.size

      override fun sessionConfig(state: GuessWhoSessionState) = state.sessionConfig

      override fun stepDownState(state: GuessWhoSessionState) = state.stepDownState

      override fun currentIncorrectAttemptCount(state: GuessWhoSessionState) =
        state.currentRound!!.incorrectAttemptCount

      override fun currentIsStepDownApplied(state: GuessWhoSessionState) = state.currentRound!!.isStepDownApplied

      override fun submitWrongAttempt(state: GuessWhoSessionState): GuessWhoSessionState {
        val round = state.currentRound!!
        val wrong =
          round.options.first {
            it.id != round.prompt.targetCharacter.id && it.id !in round.eliminatedCharacterIds
          }
        return GuessWhoSessionEngine.submitAnswer(state, wrong.id).state
      }

      override fun completeCurrentRound(state: GuessWhoSessionState): GuessWhoSessionState {
        val targetId =
          state.currentRound!!
            .prompt.targetCharacter.id
        return GuessWhoSessionEngine.submitAnswer(state, targetId).state
      }

      override fun advance(state: GuessWhoSessionState) = GuessWhoSessionEngine.advanceToNextRound(state)

      override fun allMetadata(state: GuessWhoSessionState) = state.rounds.map { it.prompt.metadata }

      override fun withoutScaffolding(state: GuessWhoSessionState) =
        state.copy(sessionConfig = state.sessionConfig.copy(learningPhase = null))
    }
  }

  private fun guessWhoDescribeAdapter(): EngineAdapter<GuessWhoDescribeSessionState> {
    val characters = BuiltInGuessWhoCatalog.getCharacters()
    return object : EngineAdapter<GuessWhoDescribeSessionState> {
      override val name = "GuessWhoDescribeEngine"
      override val maxValidRoundCount = characters.size
      override val stepDownTriggerRoundIndex = 0

      override fun create(
        config: SessionConfig,
        random: Random,
      ) = GuessWhoDescribeEngine.createSession(characters, random, sessionConfig = config)

      override fun roundCount(state: GuessWhoDescribeSessionState) = state.rounds.size

      override fun sessionConfig(state: GuessWhoDescribeSessionState) = state.sessionConfig

      override fun stepDownState(state: GuessWhoDescribeSessionState) = state.stepDownState

      override fun currentIncorrectAttemptCount(state: GuessWhoDescribeSessionState) =
        state.currentRound!!.incorrectAttemptCount

      override fun currentIsStepDownApplied(state: GuessWhoDescribeSessionState) =
        state.currentRound!!.isStepDownApplied

      override fun submitWrongAttempt(state: GuessWhoDescribeSessionState): GuessWhoDescribeSessionState {
        var next = GuessWhoDescribeEngine.clearTiles(state)
        next = GuessWhoDescribeEngine.appendTile(next, DescriptionTileId.VERB_HAS)
        return GuessWhoDescribeEngine.submitDescription(next).state
      }

      override fun completeCurrentRound(state: GuessWhoDescribeSessionState): GuessWhoDescribeSessionState {
        var next = GuessWhoDescribeEngine.clearTiles(state)
        val round = next.currentRound!!
        uniqueDescriptionFor(round.targetCharacter, round.candidates).forEach { tile ->
          next = GuessWhoDescribeEngine.appendTile(next, tile)
        }
        return GuessWhoDescribeEngine.submitDescription(next).state
      }

      override fun advance(state: GuessWhoDescribeSessionState) = GuessWhoDescribeEngine.advanceToNextRound(state)

      override fun allMetadata(state: GuessWhoDescribeSessionState) = state.rounds.map { it.metadata }

      override fun withoutScaffolding(state: GuessWhoDescribeSessionState) =
        state.copy(
          sessionConfig = state.sessionConfig.copy(learningPhase = null),
          rounds = state.rounds.map { it.copy(isStarterModelVisible = false) },
        )
    }
  }

  private fun memorySpanAdapter(): EngineAdapter<MemorySpanSessionState> {
    val words = LexiconWordId.entries
    return object : EngineAdapter<MemorySpanSessionState> {
      override val name = "MemorySpanSessionEngine"
      override val maxValidRoundCount = words.size

      // Round 1 is TWO_ITEMS; round 2 is TWO_ITEMS_WITH_DISTRACTOR (downgrades).
      override val stepDownTriggerRoundIndex = 1

      override fun create(
        config: SessionConfig,
        random: Random,
      ) = MemorySpanSessionEngine.createSession(words, random, config)

      override fun roundCount(state: MemorySpanSessionState) = state.rounds.size

      override fun sessionConfig(state: MemorySpanSessionState) = state.sessionConfig

      override fun stepDownState(state: MemorySpanSessionState) = state.stepDownState

      override fun currentIncorrectAttemptCount(state: MemorySpanSessionState) =
        state.currentRound!!.incorrectAttemptCount

      override fun currentIsStepDownApplied(state: MemorySpanSessionState) = state.currentRound!!.isStepDownApplied

      override fun submitWrongAttempt(state: MemorySpanSessionState): MemorySpanSessionState {
        val round = state.currentRound!!
        val wrong =
          round.options.first {
            it != round.sequence[round.placedCount] && it !in round.eliminatedOptionIds
          }
        return MemorySpanSessionEngine.submitSelection(state, wrong).state
      }

      override fun completeCurrentRound(state: MemorySpanSessionState) =
        state.currentRound!!.sequence.fold(state) { current, wordId ->
          MemorySpanSessionEngine.submitSelection(current, wordId).state
        }

      override fun advance(state: MemorySpanSessionState) = MemorySpanSessionEngine.advanceToNextRound(state)

      override fun allMetadata(state: MemorySpanSessionState) = state.rounds.map { it.metadata }

      override fun withoutScaffolding(state: MemorySpanSessionState) =
        state.copy(sessionConfig = state.sessionConfig.copy(learningPhase = null))
    }
  }

  private fun uniqueDescriptionFor(
    target: GuessWhoCharacter,
    candidates: List<GuessWhoCharacter>,
  ): List<DescriptionTileId> {
    val subject =
      if (target.gender == CharacterGender.MASCULINE) {
        DescriptionTileId.SUBJECT_HE
      } else {
        DescriptionTileId.SUBJECT_SHE
      }
    val hair =
      if (target.hairColor == HairColor.BLOND) {
        DescriptionTileId.TRAIT_BLOND_HAIR
      } else {
        DescriptionTileId.TRAIT_BROWN_HAIR
      }
    val tiles =
      mutableListOf(
        subject,
        DescriptionTileId.VERB_HAS,
        hair,
        if (target.hasGlasses) DescriptionTileId.CONNECTOR_AND else DescriptionTileId.TRAIT_NO_GLASSES,
      )
    if (target.hasGlasses) tiles += DescriptionTileId.TRAIT_GLASSES
    tiles +=
      if (target.hasHat) {
        listOf(DescriptionTileId.CONNECTOR_AND, DescriptionTileId.TRAIT_HAT)
      } else {
        listOf(DescriptionTileId.TRAIT_NO_HAT)
      }
    check(GuessWhoDescribeEngine.evaluateTiles(tiles, target, candidates) is DescriptionCheckResult.UniqueMatch)
    return tiles
  }
}
