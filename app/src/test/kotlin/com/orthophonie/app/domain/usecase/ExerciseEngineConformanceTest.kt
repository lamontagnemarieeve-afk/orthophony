package com.orthophonie.app.domain.usecase

import com.orthophonie.app.data.guesswho.BuiltInGuessWhoCatalog
import com.orthophonie.app.domain.model.DescriptionTileId
import com.orthophonie.app.domain.model.DesignIssue
import com.orthophonie.app.domain.model.ExerciseMetadata
import com.orthophonie.app.domain.model.GuessWhoCharacter
import com.orthophonie.app.domain.model.GuessWhoDescribeSessionState
import com.orthophonie.app.domain.model.GuessWhoSessionState
import com.orthophonie.app.domain.model.LearningPhase
import com.orthophonie.app.domain.model.LexiconSessionState
import com.orthophonie.app.domain.model.LexiconTheme
import com.orthophonie.app.domain.model.LexiconThemeId
import com.orthophonie.app.domain.model.LexiconWordId
import com.orthophonie.app.domain.model.MemorySpanRound
import com.orthophonie.app.domain.model.MemorySpanSessionState
import com.orthophonie.app.fixtures.aLexiconTheme
import com.orthophonie.app.fixtures.answerCurrentRoundWrongly
import com.orthophonie.app.fixtures.completeCurrentRound
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe
import org.junit.Test
import kotlin.random.Random

class ExerciseEngineConformanceTest {
  @Test
  fun `Given any offered session length, When an engine starts a session, Then it has that many rounds`() {
    engines.forEach { engine ->
      AVAILABLE_ROUND_COUNTS.forEach { roundCount ->
        // Arrange
        val sessionConfig: SessionConfig = SessionConfig(roundCount = roundCount)

        // Act
        val session: EngineSession = engine.start(sessionConfig, Random(42))

        // Assert
        withClue("${engine.name}: expected $roundCount rounds") { session.roundCount shouldBe roundCount }
        session.sessionConfig.roundCount shouldBe roundCount
      }
    }
  }

  @Test
  fun `Given any offered session length, When an engine starts a session, Then step-down is off and configured`() {
    engines.forEach { engine ->
      AVAILABLE_ROUND_COUNTS.forEach { roundCount ->
        // Arrange
        val sessionConfig: SessionConfig = SessionConfig(roundCount = roundCount)

        // Act
        val session: EngineSession = engine.start(sessionConfig, Random(42))

        // Assert
        withClue(engine.name) {
          session.stepDownState.errorThreshold shouldBe session.sessionConfig.stepDownErrorThreshold
          session.stepDownState.isStepDownActive shouldBe false
        }
      }
    }
  }

  @Test
  fun `Given more rounds than the content holds, When an engine starts a session, Then it is rejected`() {
    engines.forEach { engine ->
      // Arrange
      val tooManyRounds: Int = engine.maxValidRoundCount + 1

      // Act and Assert
      withClue(engine.name) {
        shouldThrow<IllegalArgumentException> { engine.start(SessionConfig(roundCount = tooManyRounds), Random(42)) }
      }
    }
  }

  @Test
  fun `Given a session of zero rounds, When an engine starts it, Then it is rejected`() {
    engines.forEach { engine ->
      // Arrange
      val noRounds: Int = 0

      // Act and Assert
      withClue(engine.name) {
        shouldThrow<IllegalArgumentException> { engine.start(SessionConfig(roundCount = noRounds), Random(42)) }
      }
    }
  }

  @Test
  fun `Given rounds won first try, When the step-down trigger round is reached, Then step-down is off`() {
    forEachEngineAndPhase { engine, learningPhase ->
      // Arrange
      val firstSession: EngineSession = aStepDownSession(engine, learningPhase)

      // Act
      val session: EngineSession = winRounds(firstSession, engine.stepDownTriggerRoundIndex)

      // Assert
      withClue("${engine.name}: step-down should start inactive") {
        session.stepDownState.isStepDownActive shouldBe false
      }
    }
  }

  @Test
  fun `Given a threshold of two errors, When one wrong answer is given, Then step-down stays off`() {
    forEachEngineAndPhase { engine, learningPhase ->
      // Arrange
      val session: EngineSession = atTriggerRound(engine, learningPhase)

      // Act
      val afterError: EngineSession = session.answerWrongly()

      // Assert
      afterError.currentIncorrectAttemptCount shouldBe 1
      withClue("${engine.name}: 1 error should not trigger step-down at threshold 2") {
        afterError.stepDownState.isStepDownActive shouldBe false
      }
    }
  }

  @Test
  fun `Given one wrong answer, When a second wrong answer is given, Then step-down turns on`() {
    forEachEngineAndPhase { engine, learningPhase ->
      // Arrange
      val session: EngineSession = atTriggerRound(engine, learningPhase).answerWrongly()

      // Act
      val afterError: EngineSession = session.answerWrongly()

      // Assert
      afterError.currentIncorrectAttemptCount shouldBe 2
      withClue("${engine.name}: 2 errors should trigger step-down at threshold 2") {
        afterError.stepDownState.isStepDownActive shouldBe true
      }
    }
  }

  @Test
  fun `Given step-down is on, When the round is completed with help, Then step-down stays on`() {
    forEachEngineAndPhase { engine, learningPhase ->
      // Arrange
      val session: EngineSession = withStepDownTriggered(engine, learningPhase)

      // Act
      val completed: EngineSession = session.completeRound()

      // Assert
      withClue("${engine.name}: assisted win must keep step-down active") {
        completed.stepDownState.isStepDownActive shouldBe true
      }
    }
  }

  @Test
  fun `Given an assisted win with step-down on, When advancing, Then the next round is stepped down`() {
    forEachEngineAndPhase { engine, learningPhase ->
      // Arrange
      val session: EngineSession = withStepDownTriggered(engine, learningPhase).completeRound()

      // Act
      val next: EngineSession = session.advance()

      // Assert
      withClue("${engine.name}: next round must have isStepDownApplied = true") {
        next.isStepDownApplied shouldBe true
      }
    }
  }

  @Test
  fun `Given a stepped-down round, When it is won first try, Then step-down turns off`() {
    forEachEngineAndPhase { engine, learningPhase ->
      // Arrange
      val session: EngineSession = onSteppedDownRound(engine, learningPhase)

      // Act
      val completed: EngineSession = session.completeRound()

      // Assert
      withClue("${engine.name}: clean first-try win must clear step-down") {
        completed.stepDownState.isStepDownActive shouldBe false
      }
    }
  }

  @Test
  fun `Given a first-try win on a stepped-down round, When advancing, Then the next round runs normally`() {
    forEachEngineAndPhase { engine, learningPhase ->
      // Arrange
      val session: EngineSession = onSteppedDownRound(engine, learningPhase).completeRound()

      // Act
      val next: EngineSession = session.advance()

      // Assert
      withClue("${engine.name}: round after recovery must have isStepDownApplied = false") {
        next.isStepDownApplied shouldBe false
      }
    }
  }

  @Test
  fun `Given the same seed, When a learning phase is chosen, Then only the scaffolding changes`() {
    engines.forEach { engine ->
      // Arrange
      val defaultSession: EngineSession = engine.start(SessionConfig(), Random(99))
      LearningPhase.entries.forEach { learningPhase ->
        // Act
        val phasedSession: EngineSession = engine.start(SessionConfig(learningPhase = learningPhase), Random(99))

        // Assert
        withClue("${engine.name}: $learningPhase must not change round types, choices or metadata") {
          phasedSession.withoutScaffolding() shouldBe defaultSession.withoutScaffolding()
        }
      }
    }
  }

  @Test
  fun `Given a new session, When its metadata is read, Then hardcoded dosage is no longer flagged`() {
    engines.forEach { engine ->
      // Arrange
      val session: EngineSession = engine.start(SessionConfig(), Random(7))

      // Act
      val allMetadata: List<ExerciseMetadata> = session.metadata

      // Assert
      allMetadata.forEach { metadata ->
        withClue("${engine.name}: HARDCODED_DOSAGE must be removed") {
          metadata.knownDesignIssues shouldNotContain DesignIssue.HARDCODED_DOSAGE
        }
      }
    }
  }

  @Test
  fun `Given a new session, When its metadata is read, Then a missing step-down fallback is not flagged`() {
    engines.forEach { engine ->
      // Arrange
      val session: EngineSession = engine.start(SessionConfig(), Random(7))

      // Act
      val allMetadata: List<ExerciseMetadata> = session.metadata

      // Assert
      allMetadata.forEach { metadata ->
        withClue("${engine.name}: NO_STEP_DOWN_FALLBACK must be removed") {
          metadata.knownDesignIssues shouldNotContain DesignIssue.NO_STEP_DOWN_FALLBACK
        }
      }
    }
  }

  private val engines: List<Engine> =
    listOf(
      lexiconEngine(),
      guessWhoReceptiveEngine(),
      guessWhoDescribeEngine(),
      memorySpanEngine(),
    )

  private fun forEachEngineAndPhase(verify: (Engine, LearningPhase?) -> Unit) {
    (listOf(null) + LearningPhase.entries).forEach { learningPhase ->
      engines.forEach { engine -> withClue("learning phase $learningPhase") { verify(engine, learningPhase) } }
    }
  }

  private fun aStepDownSession(
    engine: Engine,
    learningPhase: LearningPhase?,
  ): EngineSession =
    engine.start(
      SessionConfig(roundCount = 6, stepDownErrorThreshold = 2, learningPhase = learningPhase),
      Random(1234),
    )

  private fun winRounds(
    session: EngineSession,
    roundCount: Int,
  ): EngineSession = (1..roundCount).fold(session) { current, _ -> current.completeRound().advance() }

  /** On a round whose successor supports a step-down fallback. */
  private fun atTriggerRound(
    engine: Engine,
    learningPhase: LearningPhase?,
  ): EngineSession = winRounds(aStepDownSession(engine, learningPhase), engine.stepDownTriggerRoundIndex)

  private fun withStepDownTriggered(
    engine: Engine,
    learningPhase: LearningPhase?,
  ): EngineSession = atTriggerRound(engine, learningPhase).answerWrongly().answerWrongly()

  private fun onSteppedDownRound(
    engine: Engine,
    learningPhase: LearningPhase?,
  ): EngineSession = withStepDownTriggered(engine, learningPhase).completeRound().advance()

  private class Engine(
    val name: String,
    val maxValidRoundCount: Int,
    val stepDownTriggerRoundIndex: Int,
    val start: (SessionConfig, Random) -> EngineSession,
  )

  /** One engine's session, seen the same way whatever the exercise. */
  private interface EngineSession {
    val roundCount: Int
    val sessionConfig: SessionConfig
    val stepDownState: StepDownState
    val currentIncorrectAttemptCount: Int
    val isStepDownApplied: Boolean
    val metadata: List<ExerciseMetadata>

    fun answerWrongly(): EngineSession

    fun completeRound(): EngineSession

    fun advance(): EngineSession

    /** The session minus the requested phase and whatever the phase is allowed to change. */
    fun withoutScaffolding(): Any
  }

  private fun lexiconEngine(): Engine {
    val theme: LexiconTheme = aLexiconTheme(LexiconThemeId.HYGIENE)
    // Round 2 is SELECT_PICTURE_FROM_AUDIO_AND_WORD; round 3 is SELECT_PICTURE_FROM_AUDIO (downgrades).
    return Engine("LexiconSessionEngine", theme.words.size, stepDownTriggerRoundIndex = 2) { config, random ->
      LexiconEngineSession(LexiconSessionEngine.createSession(theme, random, config))
    }
  }

  private fun guessWhoReceptiveEngine(): Engine {
    val characters: List<GuessWhoCharacter> = BuiltInGuessWhoCatalog.getCharacters()
    // Round 1 is ONE_TRAIT; round 2 is TWO_TRAITS (has precomputed ONE_TRAIT fallback).
    return Engine("GuessWhoSessionEngine", characters.size, stepDownTriggerRoundIndex = 1) { config, random ->
      ReceptiveEngineSession(GuessWhoSessionEngine.createSession(characters, random, config))
    }
  }

  private fun guessWhoDescribeEngine(): Engine {
    val characters: List<GuessWhoCharacter> = BuiltInGuessWhoCatalog.getCharacters()
    return Engine("GuessWhoDescribeEngine", characters.size, stepDownTriggerRoundIndex = 0) { config, random ->
      DescribeEngineSession(GuessWhoDescribeEngine.createSession(characters, random, sessionConfig = config))
    }
  }

  private fun memorySpanEngine(): Engine {
    val words: List<LexiconWordId> = LexiconWordId.entries
    // Round 1 is TWO_ITEMS; round 2 is TWO_ITEMS_WITH_DISTRACTOR (downgrades).
    return Engine("MemorySpanSessionEngine", words.size, stepDownTriggerRoundIndex = 1) { config, random ->
      MemorySpanEngineSession(MemorySpanSessionEngine.createSession(words, random, config))
    }
  }

  private class LexiconEngineSession(
    private val state: LexiconSessionState,
  ) : EngineSession {
    override val roundCount: Int get() = state.rounds.size
    override val sessionConfig: SessionConfig get() = state.sessionConfig
    override val stepDownState: StepDownState get() = state.stepDownState
    override val currentIncorrectAttemptCount: Int get() = state.currentRound!!.incorrectAttemptCount
    override val isStepDownApplied: Boolean get() = state.currentRound!!.isStepDownApplied
    override val metadata: List<ExerciseMetadata> get() = state.rounds.map { it.prompt.metadata }

    override fun answerWrongly(): EngineSession = LexiconEngineSession(answerCurrentRoundWrongly(state))

    override fun completeRound(): EngineSession = LexiconEngineSession(completeCurrentRound(state))

    override fun advance(): EngineSession = LexiconEngineSession(LexiconSessionEngine.advanceToNextRound(state))

    override fun withoutScaffolding(): Any = state.copy(sessionConfig = state.sessionConfig.copy(learningPhase = null))
  }

  private class ReceptiveEngineSession(
    private val state: GuessWhoSessionState,
  ) : EngineSession {
    override val roundCount: Int get() = state.rounds.size
    override val sessionConfig: SessionConfig get() = state.sessionConfig
    override val stepDownState: StepDownState get() = state.stepDownState
    override val currentIncorrectAttemptCount: Int get() = state.currentRound!!.incorrectAttemptCount
    override val isStepDownApplied: Boolean get() = state.currentRound!!.isStepDownApplied
    override val metadata: List<ExerciseMetadata> get() = state.rounds.map { it.prompt.metadata }

    override fun answerWrongly(): EngineSession = ReceptiveEngineSession(answerCurrentRoundWrongly(state))

    override fun completeRound(): EngineSession = ReceptiveEngineSession(completeCurrentRound(state))

    override fun advance(): EngineSession = ReceptiveEngineSession(GuessWhoSessionEngine.advanceToNextRound(state))

    override fun withoutScaffolding(): Any = state.copy(sessionConfig = state.sessionConfig.copy(learningPhase = null))
  }

  private class DescribeEngineSession(
    private val state: GuessWhoDescribeSessionState,
  ) : EngineSession {
    override val roundCount: Int get() = state.rounds.size
    override val sessionConfig: SessionConfig get() = state.sessionConfig
    override val stepDownState: StepDownState get() = state.stepDownState
    override val currentIncorrectAttemptCount: Int get() = state.currentRound!!.incorrectAttemptCount
    override val isStepDownApplied: Boolean get() = state.currentRound!!.isStepDownApplied
    override val metadata: List<ExerciseMetadata> get() = state.rounds.map { it.metadata }

    override fun answerWrongly(): EngineSession {
      val verbOnly: GuessWhoDescribeSessionState =
        GuessWhoDescribeEngine.appendTile(GuessWhoDescribeEngine.clearTiles(state), DescriptionTileId.VERB_HAS)
      return DescribeEngineSession(GuessWhoDescribeEngine.submitDescription(verbOnly).state)
    }

    override fun completeRound(): EngineSession = DescribeEngineSession(completeCurrentRound(state))

    override fun advance(): EngineSession = DescribeEngineSession(GuessWhoDescribeEngine.advanceToNextRound(state))

    override fun withoutScaffolding(): Any =
      state.copy(
        sessionConfig = state.sessionConfig.copy(learningPhase = null),
        rounds = state.rounds.map { it.copy(isStarterModelVisible = false) },
      )
  }

  private class MemorySpanEngineSession(
    private val state: MemorySpanSessionState,
  ) : EngineSession {
    override val roundCount: Int get() = state.rounds.size
    override val sessionConfig: SessionConfig get() = state.sessionConfig
    override val stepDownState: StepDownState get() = state.stepDownState
    override val currentIncorrectAttemptCount: Int get() = state.currentRound!!.incorrectAttemptCount
    override val isStepDownApplied: Boolean get() = state.currentRound!!.isStepDownApplied
    override val metadata: List<ExerciseMetadata> get() = state.rounds.map { it.metadata }

    override fun answerWrongly(): EngineSession {
      val round: MemorySpanRound = state.currentRound!!
      val wrongWord: LexiconWordId =
        round.options.first { it != round.sequence[round.placedCount] && it !in round.eliminatedOptionIds }
      return MemorySpanEngineSession(MemorySpanSessionEngine.submitSelection(state, wrongWord).state)
    }

    override fun completeRound(): EngineSession = MemorySpanEngineSession(completeCurrentRound(state))

    override fun advance(): EngineSession = MemorySpanEngineSession(MemorySpanSessionEngine.advanceToNextRound(state))

    override fun withoutScaffolding(): Any = state.copy(sessionConfig = state.sessionConfig.copy(learningPhase = null))
  }
}
