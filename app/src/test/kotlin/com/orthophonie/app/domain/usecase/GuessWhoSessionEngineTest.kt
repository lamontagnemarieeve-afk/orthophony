package com.orthophonie.app.domain.usecase

import com.orthophonie.app.data.guesswho.BuiltInGuessWhoCatalog
import com.orthophonie.app.domain.model.CalibrationId
import com.orthophonie.app.domain.model.CarryoverPromptCatalog
import com.orthophonie.app.domain.model.CarryoverPromptId
import com.orthophonie.app.domain.model.DesignIssue
import com.orthophonie.app.domain.model.DesignPrincipleId
import com.orthophonie.app.domain.model.ExerciseMetadata
import com.orthophonie.app.domain.model.GuessWhoAnswerResult
import com.orthophonie.app.domain.model.GuessWhoCharacter
import com.orthophonie.app.domain.model.GuessWhoCharacterId
import com.orthophonie.app.domain.model.GuessWhoRound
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
import com.orthophonie.app.fixtures.answerCurrentRoundWrongly
import com.orthophonie.app.fixtures.completeCurrentRound
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import org.junit.Test
import kotlin.random.Random

class GuessWhoSessionEngineTest {
  @Test
  fun `Given the built-in characters, When they are listed, Then there are eight different ones`() {
    // Arrange, Act
    val listed: List<GuessWhoCharacter> = BuiltInGuessWhoCatalog.getCharacters()

    // Assert
    listed.size shouldBe 8
    listed.map { it.id }.distinct().size shouldBe 8
  }

  @Test
  fun `Given the built-in characters, When traits are compared, Then each combination is unique`() {
    // Arrange
    val listed: List<GuessWhoCharacter> = BuiltInGuessWhoCatalog.getCharacters()

    // Act
    val combinationCount: Int = listed.map { Triple(it.gender, it.hasGlasses, it.hasHat) }.distinct().size

    // Assert
    combinationCount shouldBe 8
  }

  @Test
  fun `Given the full cast, When a session starts, Then it has six rounds with six different targets`() {
    // Arrange, Act
    val session: GuessWhoSessionState = aSession(Random(1234))

    // Assert
    session.rounds.size shouldBe 6
    session.currentRoundIndex shouldBe 0
    session.isSessionFinished shouldBe false
    session.targetCharacters
      .map { it.id }
      .distinct()
      .size shouldBe 6
  }

  @Test
  fun `Given the full cast, When a session starts, Then clues grow from one trait to three with negation`() {
    // Arrange, Act
    val session: GuessWhoSessionState = aSession(Random(1234))

    // Assert
    session.rounds.map { it.prompt.stepType } shouldBe
      listOf(
        GuessWhoStepType.ONE_TRAIT,
        GuessWhoStepType.ONE_TRAIT,
        GuessWhoStepType.TWO_TRAITS,
        GuessWhoStepType.TWO_TRAITS,
        GuessWhoStepType.THREE_TRAITS_WITH_NEGATION,
        GuessWhoStepType.THREE_TRAITS_WITH_NEGATION,
      )
  }

  @Test
  fun `Given a session, When its rounds are laid out, Then only the target matches each clue`() {
    // Arrange, Act
    val rounds: List<GuessWhoRound> = aSession(Random(1234)).rounds

    // Assert
    rounds.forEach { round ->
      val target: GuessWhoCharacter = round.prompt.targetCharacter
      round.options.size shouldBe round.prompt.stepType.optionCount
      round.options
        .map { it.id }
        .distinct()
        .size shouldBe round.options.size
      round.options shouldContain target
      round.options.filter { round.prompt.clue.matches(it) } shouldBe listOf(target)
    }
  }

  @Test
  fun `Given a session, When round metadata is read, Then it describes a verified receptive exercise`() {
    // Arrange, Act
    val rounds: List<GuessWhoRound> = aSession(Random(1234)).rounds

    // Assert
    rounds.forEach { round ->
      val metadata: ExerciseMetadata = round.prompt.metadata
      metadata.pillarId shouldBe PillarId.MORPHOSYNTAX
      metadata.targetId shouldBe TargetId.RECEPTIVE_ATTRIBUTE_IDENTIFICATION
      metadata.interactionTier shouldBe InteractionTier.INDEPENDENT_APP_VERIFIABLE
      metadata.primitiveId shouldBe InteractionPrimitive.RECEPTIVE_CHOICE
      metadata.learningPhase shouldBe LearningPhase.ACQUISITION
      metadata.knownDesignIssues shouldNotContain DesignIssue.MISSING_DECLARED_MODALITY
      metadata.knownDesignIssues shouldNotContain DesignIssue.SHORT_TERM_FLUENCY_TRAP
      metadata.verificationStatus shouldBe VerificationStatus.CLINICALLY_VERIFIED
      metadata.icfDimensions shouldContain IcfDimension.ACTIVITIES_PARTICIPATION
      metadata.modalityIds shouldContainAll
        listOf(SupportModality.SPOKEN_AUDIO, SupportModality.ORTHOGRAPHIC_PRINT)
      metadata.sourceRefs shouldContainAll listOf("SRC-DERBYSHIRE", "SRC-RONDAL-2013", "SRC-BUCKLEY")
    }
  }

  @Test
  fun `Given a session, When round metadata is read, Then every step declares a partner transfer bridge`() {
    // Arrange, Act
    val rounds: List<GuessWhoRound> = aSession(Random(1234)).rounds

    // Assert
    rounds.forEach { round ->
      val metadata: ExerciseMetadata = round.prompt.metadata
      metadata.knownDesignIssues shouldNotContain DesignIssue.NO_TRANSFER_BRIDGE
      metadata.designPrincipleIds shouldContain DesignPrincipleId.TRANSFER_CO_ENGAGEMENT
      metadata.calibrationIds shouldContain CalibrationId.DS_PARTNER_GENERALIZATION_BRIDGE
      val expectedPrompt: CarryoverPromptId =
        if (round.prompt.stepType == GuessWhoStepType.THREE_TRAITS_WITH_NEGATION) {
          CarryoverPromptId.GUESS_WHO_NEGATION_PLAY
        } else {
          CarryoverPromptId.GUESS_WHO_ONE_CLUE_ROUTINE
        }
      CarryoverPromptCatalog.findById(metadata.generalizationPromptId) shouldBe expectedPrompt
    }
  }

  @Test
  fun `Given a new round, When a wrong character is chosen, Then it is eliminated and the round stays open`() {
    // Arrange
    val session: GuessWhoSessionState = aSession(Random(99))
    val distractorId: GuessWhoCharacterId = distractorOf(session)

    // Act
    val wrongAnswer: GuessWhoAnswerResult = GuessWhoSessionEngine.submitAnswer(session, distractorId)

    // Assert
    wrongAnswer.isCorrect shouldBe false
    wrongAnswer.wasIgnored shouldBe false
    val round: GuessWhoRound = wrongAnswer.state.currentRound!!
    round.isCompleted shouldBe false
    round.hadIncorrectAttempt shouldBe true
    round.eliminatedCharacterIds shouldContain distractorId
  }

  @Test
  fun `Given an eliminated character, When it is chosen again, Then the choice is ignored`() {
    // Arrange
    val session: GuessWhoSessionState = aSession(Random(99))
    val distractorId: GuessWhoCharacterId = distractorOf(session)
    val afterWrong: GuessWhoSessionState = GuessWhoSessionEngine.submitAnswer(session, distractorId).state

    // Act
    val repeated: GuessWhoAnswerResult = GuessWhoSessionEngine.submitAnswer(afterWrong, distractorId)

    // Assert
    repeated.wasIgnored shouldBe true
  }

  @Test
  fun `Given an eliminated character, When the target is chosen, Then the round completes`() {
    // Arrange
    val session: GuessWhoSessionState = aSession(Random(99))
    val targetId: GuessWhoCharacterId =
      session.currentRound!!
        .prompt.targetCharacter.id
    val afterWrong: GuessWhoSessionState =
      GuessWhoSessionEngine.submitAnswer(session, distractorOf(session)).state

    // Act
    val rightAnswer: GuessWhoAnswerResult = GuessWhoSessionEngine.submitAnswer(afterWrong, targetId)

    // Assert
    rightAnswer.isCorrect shouldBe true
    rightAnswer.wasIgnored shouldBe false
    rightAnswer.state.currentRound!!.isCompleted shouldBe true
  }

  @Test
  fun `Given an unanswered round, When advancing, Then the session stays on it`() {
    // Arrange
    val session: GuessWhoSessionState = aSession(Random(7))

    // Act
    val skipped: GuessWhoSessionState = GuessWhoSessionEngine.advanceToNextRound(session)

    // Assert
    skipped.currentRoundIndex shouldBe 0
  }

  @Test
  fun `Given a new session, When every round is answered, Then each is counted and the session finishes`() {
    // Arrange
    var session: GuessWhoSessionState = aSession(Random(7))
    val completedCounts: MutableList<Int> = mutableListOf()

    // Act
    repeat(session.rounds.size) {
      session = completeCurrentRound(session)
      completedCounts += session.completedCount
      session = GuessWhoSessionEngine.advanceToNextRound(session)
    }

    // Assert
    completedCounts shouldBe (1..session.rounds.size).toList()
    session.isSessionFinished shouldBe true
    session.currentRound.shouldBeNull()
  }

  @Test
  fun `Given only five characters, When a session starts, Then it is rejected`() {
    // Arrange
    val fiveCharacters: List<GuessWhoCharacter> = BuiltInGuessWhoCatalog.getCharacters().take(5)

    // Act and Assert
    shouldThrow<IllegalArgumentException> { GuessWhoSessionEngine.createSession(fiveCharacters) }
  }

  @Test
  fun `Given three rounds, When a session starts, Then there is one round per clue length`() {
    // Arrange
    val roundCount: Int = 3

    // Act
    val stepTypes: List<GuessWhoStepType> = stepTypesFor(roundCount)

    // Assert
    stepTypes shouldBe
      listOf(
        GuessWhoStepType.ONE_TRAIT,
        GuessWhoStepType.TWO_TRAITS,
        GuessWhoStepType.THREE_TRAITS_WITH_NEGATION,
      )
  }

  @Test
  fun `Given four rounds, When a session starts, Then the extra round has one trait`() {
    // Arrange
    val roundCount: Int = 4

    // Act
    val stepTypes: List<GuessWhoStepType> = stepTypesFor(roundCount)

    // Assert
    stepTypes shouldBe
      listOf(
        GuessWhoStepType.ONE_TRAIT,
        GuessWhoStepType.ONE_TRAIT,
        GuessWhoStepType.TWO_TRAITS,
        GuessWhoStepType.THREE_TRAITS_WITH_NEGATION,
      )
  }

  @Test
  fun `Given six rounds, When a session starts, Then there are two rounds per clue length`() {
    // Arrange
    val roundCount: Int = 6

    // Act
    val stepTypes: List<GuessWhoStepType> = stepTypesFor(roundCount)

    // Assert
    stepTypes shouldBe
      listOf(
        GuessWhoStepType.ONE_TRAIT,
        GuessWhoStepType.ONE_TRAIT,
        GuessWhoStepType.TWO_TRAITS,
        GuessWhoStepType.TWO_TRAITS,
        GuessWhoStepType.THREE_TRAITS_WITH_NEGATION,
        GuessWhoStepType.THREE_TRAITS_WITH_NEGATION,
      )
  }

  @Test
  fun `Given a one-trait round, When its fallback is read, Then there is none`() {
    // Arrange
    val session: GuessWhoSessionState = aSession(Random(55))

    // Act
    val fallbackRound: GuessWhoRound? = session.rounds[0].fallbackRound

    // Assert
    fallbackRound.shouldBeNull()
  }

  @Test
  fun `Given harder rounds, When their fallbacks are read, Then each is one clue step easier`() {
    // Arrange
    val session: GuessWhoSessionState = aSession(Random(55))

    // Act
    val twoTraitFallback: GuessWhoRound = session.rounds[2].fallbackRound!!
    val threeTraitFallback: GuessWhoRound = session.rounds[4].fallbackRound!!

    // Assert
    twoTraitFallback.prompt.stepType shouldBe GuessWhoStepType.ONE_TRAIT
    threeTraitFallback.prompt.stepType shouldBe GuessWhoStepType.TWO_TRAITS
  }

  @Test
  fun `Given repeated errors, When advancing, Then the prepared easier round is played`() {
    // Arrange
    val session: GuessWhoSessionState = withRepeatedErrorsOnTheSecondRound()
    val expectedTarget: GuessWhoCharacter =
      session.rounds[2]
        .fallbackRound!!
        .prompt.targetCharacter

    // Act
    val next: GuessWhoSessionState = GuessWhoSessionEngine.advanceToNextRound(session)

    // Assert
    val steppedDown: GuessWhoRound = next.currentRound!!
    steppedDown.isStepDownApplied shouldBe true
    steppedDown.prompt.stepType shouldBe GuessWhoStepType.ONE_TRAIT
    steppedDown.prompt.targetCharacter shouldBe expectedTarget
  }

  @Test
  fun `Given repeated errors, When advancing, Then only the easier round's target matches its clue`() {
    // Arrange
    val session: GuessWhoSessionState = withRepeatedErrorsOnTheSecondRound()

    // Act
    val next: GuessWhoSessionState = GuessWhoSessionEngine.advanceToNextRound(session)

    // Assert
    val steppedDown: GuessWhoRound = next.currentRound!!
    steppedDown.options.filter { steppedDown.prompt.clue.matches(it) } shouldBe
      listOf(steppedDown.prompt.targetCharacter)
  }

  private fun aSession(random: Random): GuessWhoSessionState =
    GuessWhoSessionEngine.createSession(BuiltInGuessWhoCatalog.getCharacters(), random)

  private fun distractorOf(session: GuessWhoSessionState): GuessWhoCharacterId {
    val round: GuessWhoRound = session.currentRound!!
    return round.options.first { it.id != round.prompt.targetCharacter.id }.id
  }

  private fun stepTypesFor(roundCount: Int): List<GuessWhoStepType> =
    GuessWhoSessionEngine
      .createSession(BuiltInGuessWhoCatalog.getCharacters(), Random(1), SessionConfig(roundCount = roundCount))
      .rounds
      .map { it.prompt.stepType }

  private fun withRepeatedErrorsOnTheSecondRound(): GuessWhoSessionState {
    val secondRound: GuessWhoSessionState =
      GuessWhoSessionEngine.advanceToNextRound(completeCurrentRound(aSession(Random(55))))
    return completeCurrentRound(answerCurrentRoundWrongly(answerCurrentRoundWrongly(secondRound)))
  }
}
