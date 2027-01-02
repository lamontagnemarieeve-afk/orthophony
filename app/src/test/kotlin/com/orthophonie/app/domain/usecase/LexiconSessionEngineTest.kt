package com.orthophonie.app.domain.usecase

import com.orthophonie.app.data.lexicon.BuiltInLexiconCatalog
import com.orthophonie.app.domain.model.CalibrationId
import com.orthophonie.app.domain.model.CarryoverPromptCatalog
import com.orthophonie.app.domain.model.CarryoverPromptId
import com.orthophonie.app.domain.model.DesignIssue
import com.orthophonie.app.domain.model.DesignPrincipleId
import com.orthophonie.app.domain.model.ExerciseMetadata
import com.orthophonie.app.domain.model.IcfDimension
import com.orthophonie.app.domain.model.InteractionPrimitive
import com.orthophonie.app.domain.model.InteractionTier
import com.orthophonie.app.domain.model.LearningPhase
import com.orthophonie.app.domain.model.LexiconAnswerResult
import com.orthophonie.app.domain.model.LexiconRound
import com.orthophonie.app.domain.model.LexiconSessionState
import com.orthophonie.app.domain.model.LexiconStepType
import com.orthophonie.app.domain.model.LexiconTheme
import com.orthophonie.app.domain.model.LexiconThemeId
import com.orthophonie.app.domain.model.LexiconWord
import com.orthophonie.app.domain.model.LexiconWordId
import com.orthophonie.app.domain.model.PillarId
import com.orthophonie.app.domain.model.TargetId
import com.orthophonie.app.domain.model.VerificationStatus
import com.orthophonie.app.fixtures.aLexiconTheme
import com.orthophonie.app.fixtures.answerCurrentRoundWrongly
import com.orthophonie.app.fixtures.completeCurrentRound
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import org.junit.Test
import kotlin.random.Random

class LexiconSessionEngineTest {
  @Test
  fun `Given the built-in lexicon, When themes are listed, Then there are two`() {
    // Arrange, Act
    val themes: List<LexiconTheme> = BuiltInLexiconCatalog.getThemes()

    // Assert
    themes.size shouldBe 2
  }

  @Test
  fun `Given the built-in lexicon, When themes are opened, Then hygiene has six words and animals nine`() {
    // Arrange
    val wordCounts: Map<LexiconThemeId, Int> = mapOf(LexiconThemeId.HYGIENE to 6, LexiconThemeId.ANIMALS to 9)

    // Act
    val themes: Map<LexiconThemeId, LexiconTheme?> =
      wordCounts.keys.associateWith {
        BuiltInLexiconCatalog.getTheme(
          it,
        )
      }

    // Assert
    themes.forEach { (themeId, theme) ->
      val words: List<LexiconWord> = theme.shouldNotBeNull().words
      words.size shouldBe wordCounts.getValue(themeId)
      words.all { it.themeId == themeId } shouldBe true
    }
  }

  @Test
  fun `Given the hygiene theme, When a session starts, Then it has six rounds and begins at the first`() {
    // Arrange
    val hygiene: LexiconTheme = aLexiconTheme(LexiconThemeId.HYGIENE)

    // Act
    val session: LexiconSessionState = LexiconSessionEngine.createSession(hygiene, Random(1234))

    // Assert
    session.themeId shouldBe LexiconThemeId.HYGIENE
    session.rounds.size shouldBe 6
    session.currentRoundIndex shouldBe 0
    session.isSessionFinished shouldBe false
  }

  @Test
  fun `Given six rounds, When a session starts, Then three new words are re-checked in the same order`() {
    // Arrange
    val hygiene: LexiconTheme = aLexiconTheme(LexiconThemeId.HYGIENE)

    // Act
    val practised: List<LexiconWordId> = LexiconSessionEngine.createSession(hygiene, Random(1234)).practicedWordIds

    // Assert
    practised shouldBe practised.take(3) + practised.take(3)
  }

  @Test
  fun `Given six rounds, When a session starts, Then steps go from matching to choosing the written word`() {
    // Arrange
    val hygiene: LexiconTheme = aLexiconTheme(LexiconThemeId.HYGIENE)

    // Act
    val session: LexiconSessionState = LexiconSessionEngine.createSession(hygiene, Random(1234))

    // Assert
    session.rounds.map { it.prompt.stepType } shouldBe
      listOf(
        LexiconStepType.MATCH_IDENTICAL,
        LexiconStepType.MATCH_IDENTICAL,
        LexiconStepType.SELECT_PICTURE_FROM_AUDIO_AND_WORD,
        LexiconStepType.SELECT_PICTURE_FROM_AUDIO,
        LexiconStepType.SELECT_PICTURE_FROM_AUDIO,
        LexiconStepType.SELECT_WORD_FROM_PICTURE,
      )
  }

  @Test
  fun `Given a session, When its rounds are laid out, Then each offers distinct choices with the target`() {
    // Arrange
    val hygiene: LexiconTheme = aLexiconTheme(LexiconThemeId.HYGIENE)

    // Act
    val rounds: List<LexiconRound> = LexiconSessionEngine.createSession(hygiene, Random(1234)).rounds

    // Assert
    rounds.forEach { round ->
      val optionIds: List<LexiconWordId> = round.options.map { it.wordId }
      optionIds.size shouldBe round.prompt.stepType.optionCount
      optionIds.distinct().size shouldBe optionIds.size
      optionIds shouldContain round.prompt.targetWordId
    }
  }

  @Test
  fun `Given a session, When round metadata is read, Then it describes a verified receptive word exercise`() {
    // Arrange
    val hygiene: LexiconTheme = aLexiconTheme(LexiconThemeId.HYGIENE)

    // Act
    val rounds: List<LexiconRound> = LexiconSessionEngine.createSession(hygiene, Random(1234)).rounds

    // Assert
    rounds.forEach { round ->
      val metadata: ExerciseMetadata = round.prompt.metadata
      metadata.pillarId shouldBe PillarId.LEXICON
      metadata.targetId shouldBe round.prompt.stepType.targetId
      metadata.interactionTier shouldBe InteractionTier.INDEPENDENT_APP_VERIFIABLE
      metadata.primitiveId shouldBe InteractionPrimitive.RECEPTIVE_CHOICE
      metadata.learningPhase shouldBe round.prompt.stepType.learningPhase
      metadata.designPrincipleIds shouldContain DesignPrincipleId.SCAFFOLDING_FADING
      metadata.verificationStatus shouldBe VerificationStatus.CLINICALLY_VERIFIED
      metadata.icfDimensions shouldContain IcfDimension.ACTIVITIES_PARTICIPATION
      metadata.sourceRefs shouldContainAll listOf("SRC-BUCKLEY", "SRC-RONDAL-2013")
      metadata.knownDesignIssues shouldNotContain DesignIssue.AUDIO_ONLY_PROMPT_RISK
    }
  }

  @Test
  fun `Given a session, When it starts and ends, Then it moves from matching acquisition to consolidation`() {
    // Arrange
    val hygiene: LexiconTheme = aLexiconTheme(LexiconThemeId.HYGIENE)

    // Act
    val rounds: List<LexiconRound> = LexiconSessionEngine.createSession(hygiene, Random(1234)).rounds

    // Assert
    rounds
      .first()
      .prompt.metadata.targetId shouldBe TargetId.LEXICAL_MATCHING
    rounds
      .first()
      .prompt.metadata.learningPhase shouldBe LearningPhase.ACQUISITION
    rounds
      .last()
      .prompt.metadata.learningPhase shouldBe LearningPhase.CONSOLIDATION
  }

  @Test
  fun `Given either theme, When a session starts, Then every round declares a partner transfer bridge`() {
    // Arrange
    val themeIds: List<LexiconThemeId> = listOf(LexiconThemeId.HYGIENE, LexiconThemeId.ANIMALS)

    // Act
    val allMetadata: List<ExerciseMetadata> = themeIds.flatMap { metadataOfSessionFor(it) }

    // Assert
    allMetadata.forEach { metadata ->
      metadata.designPrincipleIds shouldContain DesignPrincipleId.TRANSFER_CO_ENGAGEMENT
      metadata.calibrationIds shouldContain CalibrationId.DS_PARTNER_GENERALIZATION_BRIDGE
      metadata.knownDesignIssues shouldNotContain DesignIssue.NO_TRANSFER_BRIDGE
      metadata.knownDesignIssues shouldNotContain DesignIssue.UNINFORMATIVE_FEEDBACK
    }
  }

  @Test
  fun `Given either theme, When a round names a carryover prompt, Then it fits the theme and target`() {
    // Arrange
    val themeIds: List<LexiconThemeId> = listOf(LexiconThemeId.HYGIENE, LexiconThemeId.ANIMALS)

    themeIds.forEach { themeId ->
      // Act
      val allMetadata: List<ExerciseMetadata> = metadataOfSessionFor(themeId)

      // Assert
      allMetadata.forEach { metadata ->
        val carryoverPrompt: CarryoverPromptId =
          CarryoverPromptCatalog.findById(metadata.generalizationPromptId).shouldNotBeNull()
        carryoverPrompt.themeId shouldBe themeId
        carryoverPrompt.targetIds shouldContain metadata.targetId
      }
    }
  }

  @Test
  fun `Given the animals theme, When a session starts, Then every round suggests shared looking`() {
    // Arrange
    val themeId: LexiconThemeId = LexiconThemeId.ANIMALS

    // Act
    val allMetadata: List<ExerciseMetadata> = metadataOfSessionFor(themeId)

    // Assert
    allMetadata.all {
      it.generalizationPromptId == CarryoverPromptId.ANIMALS_SHARED_LOOKING.ontologyId
    } shouldBe true
  }

  @Test
  fun `Given a new round, When a distractor is tapped, Then it is eliminated and the round stays open`() {
    // Arrange
    val session: LexiconSessionState = anAnimalsSession()
    val distractor: LexiconWordId = distractorOf(session)

    // Act
    val wrongAnswer: LexiconAnswerResult = LexiconSessionEngine.submitAnswer(session, distractor)

    // Assert
    wrongAnswer.isCorrect shouldBe false
    wrongAnswer.wasIgnored shouldBe false
    val round: LexiconRound = wrongAnswer.state.currentRound!!
    round.isCompleted shouldBe false
    round.hadIncorrectAttempt shouldBe true
    round.eliminatedOptionIds shouldContain distractor
  }

  @Test
  fun `Given an eliminated distractor, When it is tapped again, Then the tap is ignored`() {
    // Arrange
    val session: LexiconSessionState = anAnimalsSession()
    val distractor: LexiconWordId = distractorOf(session)
    val afterWrong: LexiconSessionState = LexiconSessionEngine.submitAnswer(session, distractor).state

    // Act
    val repeated: LexiconAnswerResult = LexiconSessionEngine.submitAnswer(afterWrong, distractor)

    // Assert
    repeated.wasIgnored shouldBe true
  }

  @Test
  fun `Given an eliminated distractor, When the target is tapped, Then the round completes`() {
    // Arrange
    val session: LexiconSessionState = anAnimalsSession()
    val target: LexiconWordId = session.currentRound!!.prompt.targetWordId
    val afterWrong: LexiconSessionState =
      LexiconSessionEngine.submitAnswer(session, distractorOf(session)).state

    // Act
    val rightAnswer: LexiconAnswerResult = LexiconSessionEngine.submitAnswer(afterWrong, target)

    // Assert
    rightAnswer.isCorrect shouldBe true
    rightAnswer.wasIgnored shouldBe false
    rightAnswer.state.currentRound!!.isCompleted shouldBe true
  }

  @Test
  fun `Given an unanswered round, When advancing, Then the session stays on it`() {
    // Arrange
    val session: LexiconSessionState =
      LexiconSessionEngine.createSession(aLexiconTheme(LexiconThemeId.HYGIENE), Random(7))

    // Act
    val skipped: LexiconSessionState = LexiconSessionEngine.advanceToNextRound(session)

    // Assert
    skipped.currentRoundIndex shouldBe 0
  }

  @Test
  fun `Given a new session, When every round is answered, Then each is counted and the session finishes`() {
    // Arrange
    var session: LexiconSessionState =
      LexiconSessionEngine.createSession(aLexiconTheme(LexiconThemeId.HYGIENE), Random(7))
    val completedCounts: MutableList<Int> = mutableListOf()

    // Act
    repeat(session.rounds.size) {
      session = completeCurrentRound(session)
      completedCounts += session.completedCount
      session = LexiconSessionEngine.advanceToNextRound(session)
    }

    // Assert
    completedCounts shouldBe (1..session.rounds.size).toList()
    session.isSessionFinished shouldBe true
    session.currentRound.shouldBeNull()
  }

  @Test
  fun `Given any session length, When words are picked, Then earlier words return but never back to back`() {
    // Arrange
    val hygiene: LexiconTheme = aLexiconTheme(LexiconThemeId.HYGIENE)
    val expectedNewWords: Map<Int, Int> = mapOf(1 to 1, 2 to 2, 3 to 2, 4 to 2, 5 to 3, 6 to 3)

    expectedNewWords.forEach { (roundCount, newWords) ->
      // Act
      val targets: List<LexiconWordId> =
        LexiconSessionEngine
          .createSession(hygiene, Random(3), SessionConfig(roundCount = roundCount))
          .practicedWordIds

      // Assert
      LexiconSessionEngine.newWordCount(roundCount) shouldBe newWords
      targets.distinct().size shouldBe newWords
      targets.zipWithNext().none { (previous, next) -> previous == next } shouldBe true
    }
  }

  @Test
  fun `Given a word missed once, When it is re-checked, Then the written word and audio are kept`() {
    // Arrange
    val session: LexiconSessionState = aSessionWithAMissOnTheFirstWord(Random(5))
    val missedWord: LexiconWordId = session.currentRound!!.prompt.targetWordId

    // Act
    val reCheck: LexiconSessionState = advanceThrough(session, roundCount = 3)

    // Assert
    reCheck.currentRound!!.prompt.targetWordId shouldBe missedWord
    reCheck.currentRound!!.prompt.stepType shouldBe LexiconStepType.SELECT_PICTURE_FROM_AUDIO_AND_WORD
    reCheck.stepDownState.isStepDownActive shouldBe false
  }

  @Test
  fun `Given a word found first try, When it is re-checked, Then it keeps the faded audio-only format`() {
    // Arrange
    val missedReCheck: LexiconSessionState =
      advanceThrough(aSessionWithAMissOnTheFirstWord(Random(5)), roundCount = 3)

    // Act
    val nextReCheck: LexiconSessionState = advanceThrough(missedReCheck, roundCount = 1)

    // Assert
    nextReCheck.currentRound!!.prompt.stepType shouldBe LexiconStepType.SELECT_PICTURE_FROM_AUDIO
  }

  @Test
  fun `Given a theme of three words, When a session starts, Then it is rejected`() {
    // Arrange
    val tinyTheme: LexiconTheme =
      LexiconTheme(
        id = LexiconThemeId.HYGIENE,
        words =
          listOf(
            LexiconWord(LexiconWordId.SOAP),
            LexiconWord(LexiconWordId.WATER),
            LexiconWord(LexiconWordId.TOWEL),
          ),
      )

    // Act and Assert
    shouldThrow<IllegalArgumentException> { LexiconSessionEngine.createSession(tinyTheme) }
  }

  @Test
  fun `Given three rounds, When a session starts, Then the ramp is match, audio with word, written word`() {
    // Arrange
    val roundCount: Int = 3

    // Act
    val stepTypes: List<LexiconStepType> = stepTypesFor(roundCount)

    // Assert
    stepTypes shouldBe
      listOf(
        LexiconStepType.MATCH_IDENTICAL,
        LexiconStepType.SELECT_PICTURE_FROM_AUDIO_AND_WORD,
        LexiconStepType.SELECT_WORD_FROM_PICTURE,
      )
  }

  @Test
  fun `Given four rounds, When a session starts, Then the ramp is two matches, audio, written word`() {
    // Arrange
    val roundCount: Int = 4

    // Act
    val stepTypes: List<LexiconStepType> = stepTypesFor(roundCount)

    // Assert
    stepTypes shouldBe
      listOf(
        LexiconStepType.MATCH_IDENTICAL,
        LexiconStepType.MATCH_IDENTICAL,
        LexiconStepType.SELECT_PICTURE_FROM_AUDIO,
        LexiconStepType.SELECT_WORD_FROM_PICTURE,
      )
  }

  @Test
  fun `Given six rounds requested, When a session starts, Then the full ramp is used`() {
    // Arrange
    val roundCount: Int = 6

    // Act
    val stepTypes: List<LexiconStepType> = stepTypesFor(roundCount)

    // Assert
    stepTypes shouldBe
      listOf(
        LexiconStepType.MATCH_IDENTICAL,
        LexiconStepType.MATCH_IDENTICAL,
        LexiconStepType.SELECT_PICTURE_FROM_AUDIO_AND_WORD,
        LexiconStepType.SELECT_PICTURE_FROM_AUDIO,
        LexiconStepType.SELECT_PICTURE_FROM_AUDIO,
        LexiconStepType.SELECT_WORD_FROM_PICTURE,
      )
  }

  @Test
  fun `Given more rounds than theme words, When a session starts, Then it is rejected`() {
    // Arrange
    val hygiene: LexiconTheme = aLexiconTheme(LexiconThemeId.HYGIENE)

    // Act and Assert
    shouldThrow<IllegalArgumentException> {
      LexiconSessionEngine.createSession(hygiene, sessionConfig = SessionConfig(roundCount = 7))
    }
  }

  @Test
  fun `Given step-down before a matching round, When advancing, Then the matching round is unchanged`() {
    // Arrange
    val session: LexiconSessionState = completedWithStepDown(Random(10), roundsBefore = 0)

    // Act
    val next: LexiconSessionState = LexiconSessionEngine.advanceToNextRound(session)

    // Assert
    next.currentRound!!.prompt.stepType shouldBe LexiconStepType.MATCH_IDENTICAL
    next.currentRound!!.isStepDownApplied shouldBe false
  }

  @Test
  fun `Given step-down before an audio-with-word round, When advancing, Then it becomes picture matching`() {
    // Arrange
    val matchingRound: LexiconSessionState =
      LexiconSessionEngine.advanceToNextRound(completedWithStepDown(Random(10), roundsBefore = 0))
    val session: LexiconSessionState = completeCurrentRound(triggerStepDownOnCurrentRound(matchingRound))

    // Act
    val next: LexiconSessionState = LexiconSessionEngine.advanceToNextRound(session)

    // Assert
    next.currentRound!!.prompt.stepType shouldBe LexiconStepType.MATCH_IDENTICAL
    next.currentRound!!.isStepDownApplied shouldBe true
    next.currentRound!!.options.all { it.showPicture && it.showWrittenWord } shouldBe true
  }

  @Test
  fun `Given step-down before an audio-only round, When advancing, Then the word returns with three choices`() {
    // Arrange
    val session: LexiconSessionState = completedWithStepDown(Random(11), roundsBefore = 2)

    // Act
    val next: LexiconSessionState = LexiconSessionEngine.advanceToNextRound(session)

    // Assert
    val round: LexiconRound = next.currentRound!!
    round.prompt.stepType shouldBe LexiconStepType.SELECT_PICTURE_FROM_AUDIO_AND_WORD
    round.isStepDownApplied shouldBe true
    round.options.size shouldBe 3
    round.options.map { it.wordId } shouldContain round.prompt.targetWordId
  }

  @Test
  fun `Given step-down before a written-word round, When advancing, Then pictures replace written words`() {
    // Arrange
    val session: LexiconSessionState = completedWithStepDown(Random(12), roundsBefore = 4)

    // Act
    val next: LexiconSessionState = LexiconSessionEngine.advanceToNextRound(session)

    // Assert
    val round: LexiconRound = next.currentRound!!
    round.prompt.stepType shouldBe LexiconStepType.SELECT_PICTURE_FROM_AUDIO_AND_WORD
    round.isStepDownApplied shouldBe true
    round.options.all { it.showPicture && !it.showWrittenWord } shouldBe true
  }

  @Test
  fun `Given any offered length, When a session starts, Then only re-checks show the alternate picture`() {
    // Arrange
    val hygiene: LexiconTheme = aLexiconTheme(LexiconThemeId.HYGIENE)

    AVAILABLE_ROUND_COUNTS.forEach { roundCount ->
      val newWords: Int = LexiconSessionEngine.newWordCount(roundCount)

      // Act
      val session: LexiconSessionState =
        LexiconSessionEngine.createSession(hygiene, Random(20), SessionConfig(roundCount = roundCount))

      // Assert
      session.rounds.map { it.showsAlternateExemplar } shouldBe List(roundCount) { it >= newWords }
    }
  }

  @Test
  fun `Given any offered length, When a session starts, Then fixed stimuli are no longer flagged`() {
    // Arrange
    val hygiene: LexiconTheme = aLexiconTheme(LexiconThemeId.HYGIENE)

    // Act
    val rounds: List<LexiconRound> =
      AVAILABLE_ROUND_COUNTS.flatMap { roundCount ->
        LexiconSessionEngine.createSession(hygiene, Random(20), SessionConfig(roundCount = roundCount)).rounds
      }

    // Assert
    rounds.forEach {
      it.prompt.metadata.knownDesignIssues shouldNotContain DesignIssue.FIXED_STIMULI_NO_VARIABILITY
    }
  }

  @Test
  fun `Given a missed first word, When it is re-checked, Then the familiar picture is shown`() {
    // Arrange
    val session: LexiconSessionState = aSessionWithAMissOnTheFirstWord(Random(21))

    // Act
    val reCheck: LexiconSessionState = advanceThrough(session, roundCount = 3)

    // Assert
    reCheck.currentRound!!.showsAlternateExemplar shouldBe false
  }

  private fun metadataOfSessionFor(themeId: LexiconThemeId): List<ExerciseMetadata> =
    LexiconSessionEngine.createSession(aLexiconTheme(themeId), Random(1234)).rounds.map { it.prompt.metadata }

  private fun anAnimalsSession(): LexiconSessionState =
    LexiconSessionEngine.createSession(aLexiconTheme(LexiconThemeId.ANIMALS), Random(99))

  private fun distractorOf(session: LexiconSessionState): LexiconWordId {
    val round: LexiconRound = session.currentRound!!
    return round.options.first { it.wordId != round.prompt.targetWordId }.wordId
  }

  /** One miss stays below the step-down threshold. */
  private fun aSessionWithAMissOnTheFirstWord(random: Random): LexiconSessionState =
    answerCurrentRoundWrongly(LexiconSessionEngine.createSession(aLexiconTheme(LexiconThemeId.HYGIENE), random))

  private fun advanceThrough(
    session: LexiconSessionState,
    roundCount: Int,
  ): LexiconSessionState =
    (1..roundCount).fold(session) { current, _ ->
      LexiconSessionEngine.advanceToNextRound(completeCurrentRound(current))
    }

  private fun stepTypesFor(roundCount: Int): List<LexiconStepType> =
    LexiconSessionEngine
      .createSession(aLexiconTheme(LexiconThemeId.HYGIENE), Random(1), SessionConfig(roundCount = roundCount))
      .rounds
      .map { it.prompt.stepType }

  private fun completedWithStepDown(
    random: Random,
    roundsBefore: Int,
  ): LexiconSessionState {
    val session: LexiconSessionState =
      LexiconSessionEngine.createSession(aLexiconTheme(LexiconThemeId.HYGIENE), random)
    return completeCurrentRound(triggerStepDownOnCurrentRound(advanceThrough(session, roundsBefore)))
  }

  private fun triggerStepDownOnCurrentRound(session: LexiconSessionState): LexiconSessionState =
    (1..session.sessionConfig.stepDownErrorThreshold).fold(session) { current, _ ->
      answerCurrentRoundWrongly(current)
    }
}
