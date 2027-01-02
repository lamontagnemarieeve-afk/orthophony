package com.orthophonie.app.domain.usecase

import com.orthophonie.app.data.guesswho.BuiltInGuessWhoCatalog
import com.orthophonie.app.domain.model.CalibrationId
import com.orthophonie.app.domain.model.CarryoverPromptCatalog
import com.orthophonie.app.domain.model.CarryoverPromptId
import com.orthophonie.app.domain.model.DescriptionCheckResult
import com.orthophonie.app.domain.model.DescriptionSyntaxIssue
import com.orthophonie.app.domain.model.DescriptionTileId
import com.orthophonie.app.domain.model.DesignIssue
import com.orthophonie.app.domain.model.DesignPrincipleId
import com.orthophonie.app.domain.model.ExerciseMetadata
import com.orthophonie.app.domain.model.GuessWhoCharacter
import com.orthophonie.app.domain.model.GuessWhoCharacterId
import com.orthophonie.app.domain.model.GuessWhoDescribeRound
import com.orthophonie.app.domain.model.GuessWhoDescribeSessionState
import com.orthophonie.app.domain.model.GuessWhoDescribeStepType
import com.orthophonie.app.domain.model.GuessWhoDescribeSubmitResult
import com.orthophonie.app.domain.model.IcfDimension
import com.orthophonie.app.domain.model.InteractionPrimitive
import com.orthophonie.app.domain.model.InteractionTier
import com.orthophonie.app.domain.model.LearningPhase
import com.orthophonie.app.domain.model.PillarId
import com.orthophonie.app.domain.model.SupportModality
import com.orthophonie.app.domain.model.TargetId
import com.orthophonie.app.domain.model.VerificationStatus
import com.orthophonie.app.domain.morphosyntax.DescriptionGrammar
import com.orthophonie.app.domain.morphosyntax.FrenchMorphosyntaxPack
import com.orthophonie.app.domain.morphosyntax.MorphosyntaxLanguagePack
import com.orthophonie.app.fixtures.aBoardOfEmmaJadeClaireAndNoah
import com.orthophonie.app.fixtures.aGuessWhoCharacter
import com.orthophonie.app.fixtures.appendTiles
import com.orthophonie.app.fixtures.completeCurrentRound
import com.orthophonie.app.fixtures.uniqueDescriptionFor
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import io.mockk.every
import io.mockk.mockk
import org.junit.Test
import kotlin.random.Random

class GuessWhoDescribeEngineTest {
  @Test
  fun `Given a full tile line, When one more tile is added, Then the line stays at the limit`() {
    // Arrange
    val fullSession: GuessWhoDescribeSessionState =
      appendTiles(
        aSession(Random(1)),
        List(GuessWhoDescribeEngine.MAX_SELECTED_TILES) { DescriptionTileId.VERB_HAS },
      )

    // Act
    val session: GuessWhoDescribeSessionState =
      GuessWhoDescribeEngine.appendTile(fullSession, DescriptionTileId.VERB_HAS)

    // Assert
    session.currentRound!!.selectedTiles.size shouldBe GuessWhoDescribeEngine.MAX_SELECTED_TILES
  }

  @Test
  fun `Given the full cast, When a session starts, Then it has six rounds with six different targets`() {
    // Arrange, Act
    val session: GuessWhoDescribeSessionState = aSession(Random(1234))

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
  fun `Given the full cast, When a session starts, Then two simple clauses lead to four harder rounds`() {
    // Arrange, Act
    val session: GuessWhoDescribeSessionState = aSession(Random(1234))

    // Assert
    session.rounds.map { it.stepType } shouldBe
      listOf(
        GuessWhoDescribeStepType.SIMPLE_CLAUSE,
        GuessWhoDescribeStepType.SIMPLE_CLAUSE,
        GuessWhoDescribeStepType.COMPOUND_OR_NEGATION,
        GuessWhoDescribeStepType.COMPOUND_OR_NEGATION,
        GuessWhoDescribeStepType.COMPOUND_OR_NEGATION,
        GuessWhoDescribeStepType.COMPOUND_OR_NEGATION,
      )
  }

  @Test
  fun `Given a session, When its boards are laid out, Then each has distinct candidates with the target`() {
    // Arrange, Act
    val rounds: List<GuessWhoDescribeRound> = aSession(Random(1234)).rounds

    // Assert
    rounds.forEach { round ->
      round.candidates.size shouldBe round.stepType.candidateCount
      round.candidates
        .map { it.id }
        .distinct()
        .size shouldBe round.candidates.size
      round.candidates shouldContain round.targetCharacter
    }
  }

  @Test
  fun `Given a session, When round metadata is read, Then it describes a verified expressive exercise`() {
    // Arrange, Act
    val allMetadata: List<ExerciseMetadata> = aSession(Random(1234)).rounds.map { it.metadata }

    // Assert
    allMetadata.forEach { metadata ->
      metadata.pillarId shouldBe PillarId.MORPHOSYNTAX
      metadata.targetId shouldBe TargetId.EXPRESSIVE_ATTRIBUTE_DESCRIPTION
      metadata.interactionTier shouldBe InteractionTier.INDEPENDENT_APP_VERIFIABLE
      metadata.primitiveId shouldBe InteractionPrimitive.SEQUENCE_ORDERING
      metadata.learningPhase shouldBe LearningPhase.CONSOLIDATION
      metadata.verificationStatus shouldBe VerificationStatus.CLINICALLY_VERIFIED
      metadata.icfDimensions shouldContain IcfDimension.ACTIVITIES_PARTICIPATION
      metadata.modalityIds shouldContain SupportModality.ORTHOGRAPHIC_PRINT
    }
  }

  @Test
  fun `Given a session, When known design issues are read, Then only sensory clutter remains flagged`() {
    // Arrange, Act
    val allMetadata: List<ExerciseMetadata> = aSession(Random(1234)).rounds.map { it.metadata }

    // Assert
    allMetadata.forEach { metadata ->
      metadata.knownDesignIssues shouldNotContain DesignIssue.UNINFORMATIVE_FEEDBACK
      metadata.knownDesignIssues shouldNotContain DesignIssue.MISSING_SCAFFOLDING_MODEL
      metadata.knownDesignIssues shouldContain DesignIssue.SENSORY_CLUTTER
      metadata.knownDesignIssues shouldNotContain DesignIssue.MISSING_DECLARED_MODALITY
      metadata.knownDesignIssues shouldNotContain DesignIssue.NO_TRANSFER_BRIDGE
      metadata.knownDesignIssues shouldNotContain DesignIssue.SHORT_TERM_FLUENCY_TRAP
    }
  }

  @Test
  fun `Given a session, When round metadata is read, Then scaffolding and transfer calibrations are declared`() {
    // Arrange, Act
    val allMetadata: List<ExerciseMetadata> = aSession(Random(1234)).rounds.map { it.metadata }

    // Assert
    allMetadata.forEach { metadata ->
      metadata.designPrincipleIds shouldContain DesignPrincipleId.SCAFFOLDING_FADING
      metadata.designPrincipleIds shouldContain DesignPrincipleId.TRANSFER_CO_ENGAGEMENT
      metadata.calibrationIds shouldContain CalibrationId.DS_VISUAL_ORTHOGRAPHIC_SCAFFOLDING
      metadata.calibrationIds shouldContain CalibrationId.DS_CLEAR_AUDIO_VISUAL_FEEDBACK
      metadata.calibrationIds shouldContain CalibrationId.DS_PARTNER_GENERALIZATION_BRIDGE
    }
  }

  @Test
  fun `Given a session, When carryover prompts are read, Then each fits its round's difficulty`() {
    // Arrange, Act
    val rounds: List<GuessWhoDescribeRound> = aSession(Random(1234)).rounds

    // Assert
    rounds.forEach { round ->
      val expectedPrompt: CarryoverPromptId =
        if (round.stepType == GuessWhoDescribeStepType.SIMPLE_CLAUSE) {
          CarryoverPromptId.GUESS_WHO_PARTNER_DESCRIBE_TURN
        } else {
          CarryoverPromptId.GUESS_WHO_NEGATION_PLAY
        }
      CarryoverPromptCatalog.findById(round.metadata.generalizationPromptId) shouldBe expectedPrompt
    }
  }

  @Test
  fun `Given no tiles, When the description is checked, Then it is empty`() {
    // Arrange
    val noTiles: Array<DescriptionTileId> = emptyArray()

    // Act
    val result: DescriptionCheckResult = checkAgainstLucas(*noTiles)

    // Assert
    result shouldBe DescriptionCheckResult.Empty
  }

  @Test
  fun `Given a verb with no subject, When the description is checked, Then the subject is missing`() {
    // Arrange
    val verb: DescriptionTileId = DescriptionTileId.VERB_WEARS

    // Act
    val result: DescriptionCheckResult = checkAgainstLucas(verb)

    // Assert
    result shouldBe syntaxProblem(DescriptionSyntaxIssue.MISSING_SUBJECT)
  }

  @Test
  fun `Given the verb before the subject, When the description is checked, Then the order is wrong`() {
    // Arrange
    val tiles: Array<DescriptionTileId> =
      arrayOf(DescriptionTileId.VERB_WEARS, DescriptionTileId.SUBJECT_HE, DescriptionTileId.TRAIT_HAT)

    // Act
    val result: DescriptionCheckResult = checkAgainstLucas(*tiles)

    // Assert
    result shouldBe syntaxProblem(DescriptionSyntaxIssue.WRONG_ORDER)
  }

  @Test
  fun `Given only a subject, When the description is checked, Then the verb is missing`() {
    // Arrange
    val subject: DescriptionTileId = DescriptionTileId.SUBJECT_HE

    // Act
    val result: DescriptionCheckResult = checkAgainstLucas(subject)

    // Assert
    result shouldBe syntaxProblem(DescriptionSyntaxIssue.MISSING_VERB)
  }

  @Test
  fun `Given a subject and verb only, When the description is checked, Then the trait is missing`() {
    // Arrange
    val tiles: Array<DescriptionTileId> = arrayOf(DescriptionTileId.SUBJECT_HE, DescriptionTileId.VERB_WEARS)

    // Act
    val result: DescriptionCheckResult = checkAgainstLucas(*tiles)

    // Assert
    result shouldBe syntaxProblem(DescriptionSyntaxIssue.MISSING_TRAIT)
  }

  @Test
  fun `Given a sentence ending on and, When the description is checked, Then a trait is missing`() {
    // Arrange
    val tiles: Array<DescriptionTileId> =
      arrayOf(
        DescriptionTileId.SUBJECT_HE,
        DescriptionTileId.VERB_WEARS,
        DescriptionTileId.TRAIT_HAT,
        DescriptionTileId.CONNECTOR_AND,
      )

    // Act
    val result: DescriptionCheckResult = checkAgainstLucas(*tiles)

    // Assert
    result shouldBe syntaxProblem(DescriptionSyntaxIssue.MISSING_TRAIT)
  }

  @Test
  fun `Given wears with hair colour, When the description is checked, Then verb and trait disagree`() {
    // Arrange
    val tiles: Array<DescriptionTileId> =
      arrayOf(DescriptionTileId.SUBJECT_HE, DescriptionTileId.VERB_WEARS, DescriptionTileId.TRAIT_BLOND_HAIR)

    // Act
    val result: DescriptionCheckResult = checkAgainstLucas(*tiles)

    // Assert
    result shouldBe syntaxProblem(DescriptionSyntaxIssue.VERB_TRAIT_MISMATCH)
  }

  @Test
  fun `Given the hat said twice, When the description is checked, Then the trait is duplicated`() {
    // Arrange
    val tiles: Array<DescriptionTileId> =
      arrayOf(
        DescriptionTileId.SUBJECT_HE,
        DescriptionTileId.VERB_WEARS,
        DescriptionTileId.TRAIT_HAT,
        DescriptionTileId.CONNECTOR_AND,
        DescriptionTileId.TRAIT_HAT,
      )

    // Act
    val result: DescriptionCheckResult = checkAgainstLucas(*tiles)

    // Assert
    result shouldBe syntaxProblem(DescriptionSyntaxIssue.DUPLICATE_TRAIT)
  }

  @Test
  fun `Given a hat and no hat together, When the description is checked, Then it is a contradiction`() {
    // Arrange
    val tiles: Array<DescriptionTileId> =
      arrayOf(
        DescriptionTileId.SUBJECT_HE,
        DescriptionTileId.VERB_WEARS,
        DescriptionTileId.TRAIT_HAT,
        DescriptionTileId.TRAIT_NO_HAT,
      )

    // Act
    val result: DescriptionCheckResult = checkAgainstLucas(*tiles)

    // Assert
    result shouldBe syntaxProblem(DescriptionSyntaxIssue.CONTRADICTION)
  }

  @Test
  fun `Given the wrong pronoun, When checked for Emma, Then it matches Noah instead`() {
    // Arrange
    val tiles: Array<DescriptionTileId> =
      arrayOf(DescriptionTileId.SUBJECT_HE, DescriptionTileId.VERB_WEARS, DescriptionTileId.TRAIT_GLASSES)

    // Act
    val result: DescriptionCheckResult = checkAgainstEmma(*tiles)

    // Assert
    result shouldBe DescriptionCheckResult.DoesNotMatchTarget(setOf(GuessWhoCharacterId.NOAH))
  }

  @Test
  fun `Given a trait two girls share, When checked for Emma, Then it is ambiguous`() {
    // Arrange
    val tiles: Array<DescriptionTileId> =
      arrayOf(DescriptionTileId.SUBJECT_SHE, DescriptionTileId.VERB_WEARS, DescriptionTileId.TRAIT_GLASSES)

    // Act
    val result: DescriptionCheckResult = checkAgainstEmma(*tiles)

    // Assert
    result shouldBe
      DescriptionCheckResult.Ambiguous(setOf(GuessWhoCharacterId.EMMA, GuessWhoCharacterId.CLAIRE))
  }

  @Test
  fun `Given glasses and no hat, When checked for Emma, Then the negation singles Emma out`() {
    // Arrange
    val tiles: Array<DescriptionTileId> =
      arrayOf(
        DescriptionTileId.SUBJECT_SHE,
        DescriptionTileId.VERB_WEARS,
        DescriptionTileId.TRAIT_GLASSES,
        DescriptionTileId.TRAIT_NO_HAT,
      )

    // Act
    val result: DescriptionCheckResult = checkAgainstEmma(*tiles)

    // Assert
    result shouldBe DescriptionCheckResult.UniqueMatch(GuessWhoCharacterId.EMMA)
  }

  @Test
  fun `Given blond hair and glasses, When checked for Emma, Then the pair singles Emma out`() {
    // Arrange
    val tiles: Array<DescriptionTileId> =
      arrayOf(
        DescriptionTileId.SUBJECT_SHE,
        DescriptionTileId.VERB_HAS,
        DescriptionTileId.TRAIT_BLOND_HAIR,
        DescriptionTileId.CONNECTOR_AND,
        DescriptionTileId.TRAIT_GLASSES,
      )

    // Act
    val result: DescriptionCheckResult = checkAgainstEmma(*tiles)

    // Assert
    result shouldBe DescriptionCheckResult.UniqueMatch(GuessWhoCharacterId.EMMA)
  }

  @Test
  fun `Given all eight characters, When each is fully described, Then each description is unique`() {
    // Arrange
    val cast: List<GuessWhoCharacter> = BuiltInGuessWhoCatalog.getCharacters()

    cast.forEach { target ->
      val tiles: List<DescriptionTileId> = uniqueDescriptionFor(target, cast)

      // Act
      val result: DescriptionCheckResult = GuessWhoDescribeEngine.evaluateTiles(tiles, target, cast)

      // Assert
      withClue("Expected unique description for ${target.id} using $tiles") {
        result shouldBe DescriptionCheckResult.UniqueMatch(target.id)
      }
    }
  }

  @Test
  fun `Given only a verb is placed, When it is submitted, Then the round records a failed attempt`() {
    // Arrange
    val session: GuessWhoDescribeSessionState =
      GuessWhoDescribeEngine.appendTile(aSession(Random(7)), DescriptionTileId.VERB_HAS)

    // Act
    val submitted: GuessWhoDescribeSubmitResult = GuessWhoDescribeEngine.submitDescription(session)

    // Assert
    submitted.isUniqueSuccess shouldBe false
    submitted.state.currentRound!!.hadIncorrectAttempt shouldBe true
  }

  @Test
  fun `Given feedback on a wrong sentence, When the tile is removed, Then the feedback is cleared`() {
    // Arrange
    val session: GuessWhoDescribeSessionState = submitVerbOnly(aSession(Random(7)))

    // Act
    val edited: GuessWhoDescribeSessionState = GuessWhoDescribeEngine.removeTileAt(session, 0)

    // Assert
    edited.currentRound!!.selectedTiles.shouldBeEmpty()
    edited.currentRound!!.lastCheckResult.shouldBeNull()
  }

  @Test
  fun `Given an uncompleted round, When advancing, Then the session stays on it`() {
    // Arrange
    val session: GuessWhoDescribeSessionState = aSession(Random(7))

    // Act
    val skipped: GuessWhoDescribeSessionState = GuessWhoDescribeEngine.advanceToNextRound(session)

    // Assert
    skipped.currentRoundIndex shouldBe 0
  }

  @Test
  fun `Given a missed first try, When every round is described, Then each counts and the session finishes`() {
    // Arrange
    var session: GuessWhoDescribeSessionState =
      GuessWhoDescribeEngine.removeTileAt(submitVerbOnly(aSession(Random(7))), 0)
    val successes: MutableList<Boolean> = mutableListOf()
    val completedCounts: MutableList<Int> = mutableListOf()

    // Act
    repeat(session.rounds.size) {
      val round: GuessWhoDescribeRound = session.currentRound!!
      val described: GuessWhoDescribeSessionState =
        appendTiles(session, uniqueDescriptionFor(round.targetCharacter, round.candidates))
      val submitted: GuessWhoDescribeSubmitResult = GuessWhoDescribeEngine.submitDescription(described)
      successes += submitted.isUniqueSuccess
      completedCounts += submitted.state.completedCount
      session = GuessWhoDescribeEngine.advanceToNextRound(submitted.state)
    }

    // Assert
    successes shouldBe List(session.rounds.size) { true }
    completedCounts shouldBe (1..session.rounds.size).toList()
    session.isSessionFinished shouldBe true
    session.currentRound.shouldBeNull()
  }

  @Test
  fun `Given only five characters, When a session starts, Then it is rejected`() {
    // Arrange
    val fiveCharacters: List<GuessWhoCharacter> = BuiltInGuessWhoCatalog.getCharacters().take(5)

    // Act and Assert
    shouldThrow<IllegalArgumentException> { GuessWhoDescribeEngine.createSession(fiveCharacters) }
  }

  @Test
  fun `Given three rounds, When a session starts, Then one simple clause leads to two harder rounds`() {
    // Arrange
    val roundCount: Int = 3

    // Act
    val stepTypes: List<GuessWhoDescribeStepType> = stepTypesFor(roundCount)

    // Assert
    stepTypes shouldBe
      listOf(
        GuessWhoDescribeStepType.SIMPLE_CLAUSE,
        GuessWhoDescribeStepType.COMPOUND_OR_NEGATION,
        GuessWhoDescribeStepType.COMPOUND_OR_NEGATION,
      )
  }

  @Test
  fun `Given four rounds, When a session starts, Then two simple clauses lead to two harder rounds`() {
    // Arrange
    val roundCount: Int = 4

    // Act
    val stepTypes: List<GuessWhoDescribeStepType> = stepTypesFor(roundCount)

    // Assert
    stepTypes shouldBe
      listOf(
        GuessWhoDescribeStepType.SIMPLE_CLAUSE,
        GuessWhoDescribeStepType.SIMPLE_CLAUSE,
        GuessWhoDescribeStepType.COMPOUND_OR_NEGATION,
        GuessWhoDescribeStepType.COMPOUND_OR_NEGATION,
      )
  }

  @Test
  fun `Given six rounds requested, When a session starts, Then the full ramp is used`() {
    // Arrange
    val roundCount: Int = 6

    // Act
    val stepTypes: List<GuessWhoDescribeStepType> = stepTypesFor(roundCount)

    // Assert
    stepTypes shouldBe
      listOf(
        GuessWhoDescribeStepType.SIMPLE_CLAUSE,
        GuessWhoDescribeStepType.SIMPLE_CLAUSE,
        GuessWhoDescribeStepType.COMPOUND_OR_NEGATION,
        GuessWhoDescribeStepType.COMPOUND_OR_NEGATION,
        GuessWhoDescribeStepType.COMPOUND_OR_NEGATION,
        GuessWhoDescribeStepType.COMPOUND_OR_NEGATION,
      )
  }

  @Test
  fun `Given default settings, When a session starts, Then the starter model is hidden`() {
    // Arrange
    val seeds: List<Int> = listOf(13, 19)

    // Act
    val sessions: List<GuessWhoDescribeSessionState> = seeds.map { aSession(Random(it)) }

    // Assert
    sessions.forEach { it.currentRound!!.isStarterModelVisible shouldBe false }
  }

  @Test
  fun `Given no tiles, When it is submitted, Then it does not count as an error`() {
    // Arrange
    val session: GuessWhoDescribeSessionState = aSession(Random(13))

    // Act
    val submitted: GuessWhoDescribeSubmitResult = GuessWhoDescribeEngine.submitDescription(session)

    // Assert
    submitted.result shouldBe DescriptionCheckResult.Empty
    submitted.state.currentRound!!.incorrectAttemptCount shouldBe 0
    submitted.state.stepDownState.isStepDownActive shouldBe false
  }

  @Test
  fun `Given a new round, When one wrong sentence is submitted, Then the model stays hidden`() {
    // Arrange
    val session: GuessWhoDescribeSessionState = aSession(Random(13))

    // Act
    val failed: GuessWhoDescribeSessionState = submitVerbOnly(session)

    // Assert
    failed.currentRound!!.incorrectAttemptCount shouldBe 1
    failed.currentRound!!.isStarterModelVisible shouldBe false
    failed.stepDownState.isStepDownActive shouldBe false
  }

  @Test
  fun `Given one wrong sentence, When it is submitted again, Then step-down shows the starter model`() {
    // Arrange
    val session: GuessWhoDescribeSessionState = submitVerbOnly(aSession(Random(13)))

    // Act
    val failedTwice: GuessWhoDescribeSessionState = GuessWhoDescribeEngine.submitDescription(session).state

    // Assert
    failedTwice.currentRound!!.incorrectAttemptCount shouldBe 2
    failedTwice.currentRound!!.isStarterModelVisible shouldBe true
    failedTwice.stepDownState.isStepDownActive shouldBe true
  }

  @Test
  fun `Given step-down is on, When the round is completed with help, Then step-down stays on`() {
    // Arrange
    val session: GuessWhoDescribeSessionState = withStepDownTriggered()

    // Act
    val completed: GuessWhoDescribeSessionState = completeCurrentRound(session)

    // Assert
    completed.stepDownState.isStepDownActive shouldBe true
  }

  @Test
  fun `Given an assisted win with step-down on, When advancing, Then the next round shows the model`() {
    // Arrange
    val session: GuessWhoDescribeSessionState = completeCurrentRound(withStepDownTriggered())

    // Act
    val next: GuessWhoDescribeSessionState = GuessWhoDescribeEngine.advanceToNextRound(session)

    // Assert
    next.currentRound!!.isStepDownApplied shouldBe true
    next.currentRound!!.isStarterModelVisible shouldBe true
  }

  @Test
  fun `Given a chosen phase or none, When a session starts, Then only acquisition shows the model`() {
    // Arrange: no phase follows the rounds' own metadata (consolidation), so the model waits for a tap.
    val learningPhases: List<LearningPhase?> = listOf(null) + LearningPhase.entries

    learningPhases.forEach { learningPhase ->
      // Act
      val session: GuessWhoDescribeSessionState = aSessionInPhase(learningPhase)

      // Assert
      session.rounds.forEach { round ->
        withClue("$learningPhase") {
          round.isStarterModelVisible shouldBe (learningPhase == LearningPhase.ACQUISITION)
        }
      }
    }
  }

  @Test
  fun `Given a chosen phase or none, When a session starts, Then recorded metadata stays consolidation`() {
    // Arrange
    val learningPhases: List<LearningPhase?> = listOf(null) + LearningPhase.entries

    // Act
    val rounds: List<GuessWhoDescribeRound> = learningPhases.flatMap { aSessionInPhase(it).rounds }

    // Assert
    rounds.forEach { it.metadata.learningPhase shouldBe LearningPhase.CONSOLIDATION }
  }

  @Test
  fun `Given a hidden model, When it is asked for, Then it is shown`() {
    // Arrange
    val session: GuessWhoDescribeSessionState = aSession(Random(19))

    // Act
    val shown: GuessWhoDescribeSessionState = GuessWhoDescribeEngine.showStarterModel(session)

    // Assert
    shown.currentRound!!.isStarterModelVisible shouldBe true
  }

  @Test
  fun `Given a visible model, When it is asked for again, Then nothing changes`() {
    // Arrange
    val shown: GuessWhoDescribeSessionState = GuessWhoDescribeEngine.showStarterModel(aSession(Random(19)))

    // Act
    val shownAgain: GuessWhoDescribeSessionState = GuessWhoDescribeEngine.showStarterModel(shown)

    // Assert
    shownAgain shouldBe shown
  }

  @Test
  fun `Given the model is shown, When a wrong sentence is submitted, Then a syntax problem is reported`() {
    // Arrange
    val shown: GuessWhoDescribeSessionState = GuessWhoDescribeEngine.showStarterModel(aSession(Random(19)))

    // Act
    val failed: GuessWhoDescribeSessionState = submitVerbOnly(shown)

    // Assert
    failed.currentRound!!.lastCheckResult.shouldBeInstanceOf<DescriptionCheckResult.SyntaxProblem>()
  }

  @Test
  fun `Given a wrong sentence, When the model is applied, Then its tiles replace it and feedback clears`() {
    // Arrange
    val failed: GuessWhoDescribeSessionState =
      submitVerbOnly(GuessWhoDescribeEngine.showStarterModel(aSession(Random(19))))
    val expectedStarter: List<DescriptionTileId> =
      FrenchMorphosyntaxPack.descriptionGrammar.starterModelFor(failed.currentRound!!.targetCharacter)

    // Act
    val applied: GuessWhoDescribeSessionState = GuessWhoDescribeEngine.applyStarterModel(failed)

    // Assert
    expectedStarter.shouldNotBeEmpty()
    applied.currentRound!!.selectedTiles shouldBe expectedStarter
    applied.currentRound!!.lastCheckResult.shouldBeNull()
    applied.currentRound!!.isStarterModelVisible shouldBe true
  }

  @Test
  fun `Given a language with no starter model, When the model is applied, Then nothing changes`() {
    // Arrange
    val session: GuessWhoDescribeSessionState = GuessWhoDescribeEngine.applyStarterModel(aSession(Random(19)))
    val languageWithoutModel: MorphosyntaxLanguagePack = aLanguageWithNoStarterModel()

    // Act
    val applied: GuessWhoDescribeSessionState =
      GuessWhoDescribeEngine.applyStarterModel(session, languageWithoutModel)

    // Assert
    applied shouldBe session
  }

  @Test
  fun `Given a completed round, When the model is asked for, Then nothing changes`() {
    // Arrange
    val completed: GuessWhoDescribeSessionState = completeCurrentRound(aSession(Random(19)))

    // Act
    val shown: GuessWhoDescribeSessionState = GuessWhoDescribeEngine.showStarterModel(completed)

    // Assert
    completed.currentRound!!.isCompleted shouldBe true
    shown shouldBe completed
  }

  @Test
  fun `Given a completed round, When the model is applied, Then nothing changes`() {
    // Arrange
    val completed: GuessWhoDescribeSessionState = completeCurrentRound(aSession(Random(19)))

    // Act
    val applied: GuessWhoDescribeSessionState = GuessWhoDescribeEngine.applyStarterModel(completed)

    // Assert
    applied shouldBe completed
  }

  private fun aSession(random: Random): GuessWhoDescribeSessionState =
    GuessWhoDescribeEngine.createSession(BuiltInGuessWhoCatalog.getCharacters(), random)

  private fun aSessionInPhase(learningPhase: LearningPhase?): GuessWhoDescribeSessionState =
    GuessWhoDescribeEngine.createSession(
      BuiltInGuessWhoCatalog.getCharacters(),
      Random(19),
      sessionConfig = SessionConfig(learningPhase = learningPhase),
    )

  private fun stepTypesFor(roundCount: Int): List<GuessWhoDescribeStepType> =
    GuessWhoDescribeEngine
      .createSession(
        BuiltInGuessWhoCatalog.getCharacters(),
        Random(1),
        sessionConfig = SessionConfig(roundCount = roundCount),
      ).rounds
      .map { it.stepType }

  private fun submitVerbOnly(session: GuessWhoDescribeSessionState): GuessWhoDescribeSessionState =
    GuessWhoDescribeEngine
      .submitDescription(GuessWhoDescribeEngine.appendTile(session, DescriptionTileId.VERB_HAS))
      .state

  /** Two failures reach the default threshold. */
  private fun withStepDownTriggered(): GuessWhoDescribeSessionState =
    GuessWhoDescribeEngine.submitDescription(submitVerbOnly(aSession(Random(13)))).state

  /** Lucas (M, blond, hat) on a board with Hugo. */
  private fun checkAgainstLucas(vararg tiles: DescriptionTileId): DescriptionCheckResult {
    val lucas: GuessWhoCharacter = aGuessWhoCharacter(GuessWhoCharacterId.LUCAS)
    val board: List<GuessWhoCharacter> = listOf(lucas, aGuessWhoCharacter(GuessWhoCharacterId.HUGO))
    return GuessWhoDescribeEngine.evaluateTiles(tiles.toList(), lucas, board)
  }

  private fun checkAgainstEmma(vararg tiles: DescriptionTileId): DescriptionCheckResult =
    GuessWhoDescribeEngine.evaluateTiles(
      tiles.toList(),
      aGuessWhoCharacter(GuessWhoCharacterId.EMMA),
      aBoardOfEmmaJadeClaireAndNoah(),
    )

  private fun syntaxProblem(issue: DescriptionSyntaxIssue): DescriptionCheckResult =
    DescriptionCheckResult.SyntaxProblem(issue)

  private fun aLanguageWithNoStarterModel(): MorphosyntaxLanguagePack {
    val grammarWithoutModel: DescriptionGrammar = mockk { every { starterModelFor(any()) } returns emptyList() }
    return mockk { every { descriptionGrammar } returns grammarWithoutModel }
  }
}
