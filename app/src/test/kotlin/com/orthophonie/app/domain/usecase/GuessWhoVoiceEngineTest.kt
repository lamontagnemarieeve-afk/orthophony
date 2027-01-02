package com.orthophonie.app.domain.usecase

import com.orthophonie.app.data.guesswho.BuiltInGuessWhoCatalog
import com.orthophonie.app.domain.model.CharacterGender
import com.orthophonie.app.domain.model.DesignIssue
import com.orthophonie.app.domain.model.ExerciseMetadata
import com.orthophonie.app.domain.model.GuessWhoCharacter
import com.orthophonie.app.domain.model.GuessWhoCharacterId
import com.orthophonie.app.domain.model.GuessWhoVoiceRound
import com.orthophonie.app.domain.model.GuessWhoVoiceSessionState
import com.orthophonie.app.domain.model.GuessWhoVoiceSubmitResult
import com.orthophonie.app.domain.model.HairColor
import com.orthophonie.app.domain.model.InteractionTier
import com.orthophonie.app.domain.model.LearningPhase
import com.orthophonie.app.domain.model.ParsedVoiceTraits
import com.orthophonie.app.domain.model.PillarId
import com.orthophonie.app.domain.model.TargetId
import com.orthophonie.app.domain.model.VerificationStatus
import com.orthophonie.app.domain.model.VoiceCheckResult
import com.orthophonie.app.fixtures.aBoardOfEmmaJadeClaireAndNoah
import com.orthophonie.app.fixtures.aGuessWhoCharacter
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import org.junit.Test
import kotlin.random.Random

class GuessWhoVoiceEngineTest {
  @Test
  fun `Given the full cast, When a voice session starts, Then it has six rounds and begins at the first`() {
    // Arrange, Act
    val session: GuessWhoVoiceSessionState = aVoiceSession(Random(1234))

    // Assert
    session.rounds.size shouldBe 6
    session.currentRoundIndex shouldBe 0
    session.isSessionFinished shouldBe false
  }

  @Test
  fun `Given a voice session, When round metadata is read, Then it is a draft sensor-gated exercise`() {
    // Arrange, Act
    val rounds: List<GuessWhoVoiceRound> = aVoiceSession(Random(1234)).rounds

    // Assert
    rounds.forEach { round ->
      val metadata: ExerciseMetadata = round.metadata
      metadata.pillarId shouldBe PillarId.MORPHOSYNTAX
      metadata.targetId shouldBe TargetId.EXPRESSIVE_VOICE_DESCRIPTION
      metadata.interactionTier shouldBe InteractionTier.FUTURE_SENSOR_GATED
      metadata.primitiveId.shouldBeNull()
      metadata.learningPhase shouldBe LearningPhase.GENERALIZATION
      metadata.knownDesignIssues shouldContain DesignIssue.SENSORY_CLUTTER
      metadata.knownDesignIssues shouldNotContain DesignIssue.SHORT_TERM_FLUENCY_TRAP
      metadata.verificationStatus shouldBe VerificationStatus.DRAFT
    }
  }

  @Test
  fun `Given a voice session, When its boards are laid out, Then each includes its target`() {
    // Arrange, Act
    val rounds: List<GuessWhoVoiceRound> = aVoiceSession(Random(1234)).rounds

    // Assert
    rounds.forEach { it.candidates shouldContain it.targetCharacter }
  }

  @Test
  fun `Given accented words and synonyms, When the sentence is parsed, Then all traits are found`() {
    // Arrange
    val sentence: String = "C’est une fille châtain avec des lunettes et une casquette !"

    // Act
    val traits: ParsedVoiceTraits = GuessWhoVoiceEngine.parseTraits(sentence)

    // Assert
    traits.gender shouldBe CharacterGender.FEMININE
    traits.hairColor shouldBe HairColor.BROWN
    traits.hasGlasses shouldBe true
    traits.hasHat shouldBe true
    traits.hasContradiction shouldBe false
  }

  @Test
  fun `Given pas de and sans negations, When the sentence is parsed, Then those traits are absent`() {
    // Arrange
    val sentence: String = "Il a les cheveux blonds, pas de lunettes et sans chapeau"

    // Act
    val traits: ParsedVoiceTraits = GuessWhoVoiceEngine.parseTraits(sentence)

    // Assert
    traits.gender shouldBe CharacterGender.MASCULINE
    traits.hairColor shouldBe HairColor.BLOND
    traits.hasGlasses shouldBe false
    traits.hasHat shouldBe false
    traits.hasContradiction shouldBe false
  }

  @Test
  fun `Given a ni ni negation, When the sentence is parsed, Then both accessories are absent`() {
    // Arrange
    val sentence: String = "Elle n’a ni lunettes ni chapeau"

    // Act
    val traits: ParsedVoiceTraits = GuessWhoVoiceEngine.parseTraits(sentence)

    // Assert
    traits.gender shouldBe CharacterGender.FEMININE
    traits.hairColor.shouldBeNull()
    traits.hasGlasses shouldBe false
    traits.hasHat shouldBe false
    traits.hasContradiction shouldBe false
  }

  @Test
  fun `Given one negated accessory, When the sentence is parsed, Then the other stays present`() {
    // Arrange
    val sentence: String = "Il porte un chapeau mais pas de lunettes"

    // Act
    val traits: ParsedVoiceTraits = GuessWhoVoiceEngine.parseTraits(sentence)

    // Assert
    traits.gender shouldBe CharacterGender.MASCULINE
    traits.hasGlasses shouldBe false
    traits.hasHat shouldBe true
    traits.hasContradiction shouldBe false
  }

  @Test
  fun `Given glasses both said and denied, When the sentence is parsed, Then it is a contradiction`() {
    // Arrange
    val sentence: String = "Il porte des lunettes sans lunettes"

    // Act
    val traits: ParsedVoiceTraits = GuessWhoVoiceEngine.parseTraits(sentence)

    // Assert
    traits.hasContradiction shouldBe true
  }

  @Test
  fun `Given small talk, When the sentence is parsed, Then no trait is found`() {
    // Arrange
    val sentence: String = "bonjour ça va bien"

    // Act
    val traits: ParsedVoiceTraits = GuessWhoVoiceEngine.parseTraits(sentence)

    // Assert
    traits.hasAnyTrait shouldBe false
  }

  @Test
  fun `Given only spaces are heard, When the description is checked, Then it is empty`() {
    // Arrange
    val transcript: String = "   "

    // Act
    val result: VoiceCheckResult = checkAgainstEmma(transcript)

    // Assert
    result shouldBe VoiceCheckResult.Empty
  }

  @Test
  fun `Given a greeting is heard, When the description is checked, Then no trait is recognised`() {
    // Arrange
    val transcript: String = "bonjour"

    // Act
    val result: VoiceCheckResult = checkAgainstEmma(transcript)

    // Assert
    result.shouldBeInstanceOf<VoiceCheckResult.NoTraitsRecognized>()
  }

  @Test
  fun `Given both il and elle are heard, When the description is checked, Then it is a contradiction`() {
    // Arrange
    val transcript: String = "il et elle portent un chapeau"

    // Act
    val result: VoiceCheckResult = checkAgainstEmma(transcript)

    // Assert
    result.shouldBeInstanceOf<VoiceCheckResult.Contradiction>()
  }

  @Test
  fun `Given the wrong pronoun is heard, When checked for Emma, Then it points to Noah instead`() {
    // Arrange
    val transcript: String = "il porte des lunettes"

    // Act
    val result: VoiceCheckResult = checkAgainstEmma(transcript)

    // Assert
    result
      .shouldBeInstanceOf<VoiceCheckResult.DoesNotMatchTarget>()
      .matchingCharacterIds shouldBe setOf(GuessWhoCharacterId.NOAH)
  }

  @Test
  fun `Given a trait two girls share, When checked for Emma, Then it is ambiguous`() {
    // Arrange
    val transcript: String = "elle porte des lunettes"

    // Act
    val result: VoiceCheckResult = checkAgainstEmma(transcript)

    // Assert
    result
      .shouldBeInstanceOf<VoiceCheckResult.Ambiguous>()
      .matchingCharacterIds shouldBe setOf(GuessWhoCharacterId.EMMA, GuessWhoCharacterId.CLAIRE)
  }

  @Test
  fun `Given hair and glasses are heard, When checked for Emma, Then only Emma matches`() {
    // Arrange
    val transcript: String = "elle a les cheveux blonds et des lunettes"

    // Act
    val result: VoiceCheckResult = checkAgainstEmma(transcript)

    // Assert
    result.shouldBeInstanceOf<VoiceCheckResult.UniqueMatch>().characterId shouldBe GuessWhoCharacterId.EMMA
  }

  @Test
  fun `Given glasses without a hat is heard, When checked for Emma, Then only Emma matches`() {
    // Arrange
    val transcript: String = "elle porte des lunettes sans chapeau"

    // Act
    val result: VoiceCheckResult = checkAgainstEmma(transcript)

    // Assert
    result.shouldBeInstanceOf<VoiceCheckResult.UniqueMatch>().characterId shouldBe GuessWhoCharacterId.EMMA
  }

  @Test
  fun `Given a very long transcript, When it is submitted, Then it is cut to the maximum length`() {
    // Arrange
    val veryLongText: String = "bonjour ".repeat(80)

    // Act
    val miss: GuessWhoVoiceSubmitResult = GuessWhoVoiceEngine.submitTranscript(aVoiceSession(Random(7)), veryLongText)

    // Assert
    miss.state.currentRound!!
      .lastTranscript!!
      .length shouldBe GuessWhoVoiceEngine.MAX_TRANSCRIPT_LENGTH
  }

  @Test
  fun `Given words with no trait, When they are submitted, Then the round records a failed attempt`() {
    // Arrange
    val veryLongText: String = "bonjour ".repeat(80)

    // Act
    val miss: GuessWhoVoiceSubmitResult = GuessWhoVoiceEngine.submitTranscript(aVoiceSession(Random(7)), veryLongText)

    // Assert
    miss.isUniqueSuccess shouldBe false
    miss.wasIgnored shouldBe false
    miss.state.currentRound!!.isCompleted shouldBe false
    miss.state.currentRound!!.hadIncorrectAttempt shouldBe true
  }

  @Test
  fun `Given an unmatched round, When advancing, Then the next round starts so speech errors never block`() {
    // Arrange
    val missed: GuessWhoVoiceSessionState = aSessionWithAMissedFirstRound()

    // Act
    val next: GuessWhoVoiceSessionState = GuessWhoVoiceEngine.advanceToNextRound(missed)

    // Assert
    next.currentRoundIndex shouldBe 1
    next.completedCount shouldBe 0
    next.currentRound!!.hadIncorrectAttempt shouldBe false
  }

  @Test
  fun `Given one skipped round, When the rest are fully described, Then the session finishes with five`() {
    // Arrange
    var session: GuessWhoVoiceSessionState =
      GuessWhoVoiceEngine.advanceToNextRound(aSessionWithAMissedFirstRound())
    val successes: MutableList<Boolean> = mutableListOf()

    // Act
    while (!session.isSessionFinished) {
      val description: String = spokenDescriptionFor(session.currentRound!!.targetCharacter)
      val submitted: GuessWhoVoiceSubmitResult = GuessWhoVoiceEngine.submitTranscript(session, description)
      successes += submitted.isUniqueSuccess
      session = GuessWhoVoiceEngine.advanceToNextRound(submitted.state)
    }

    // Assert
    successes shouldBe List(5) { true }
    session.isSessionFinished shouldBe true
    session.completedCount shouldBe 5
  }

  @Test
  fun `Given silence, When it is submitted, Then it does not count as a failed attempt`() {
    // Arrange
    val session: GuessWhoVoiceSessionState = aVoiceSession(Random(7))

    // Act
    val round: GuessWhoVoiceRound = GuessWhoVoiceEngine.submitTranscript(session, "   ").state.currentRound!!

    // Assert
    round.hadIncorrectAttempt shouldBe false
  }

  private fun aVoiceSession(random: Random): GuessWhoVoiceSessionState =
    GuessWhoVoiceEngine.createSession(BuiltInGuessWhoCatalog.getCharacters(), random)

  private fun checkAgainstEmma(transcript: String): VoiceCheckResult =
    GuessWhoVoiceEngine.evaluateTranscript(
      transcript,
      aGuessWhoCharacter(GuessWhoCharacterId.EMMA),
      aBoardOfEmmaJadeClaireAndNoah(),
    )

  private fun aSessionWithAMissedFirstRound(): GuessWhoVoiceSessionState =
    GuessWhoVoiceEngine.submitTranscript(aVoiceSession(Random(7)), "bonjour ".repeat(80)).state

  private fun spokenDescriptionFor(target: GuessWhoCharacter): String {
    val subject: String = if (target.gender == CharacterGender.MASCULINE) "il" else "elle"
    val hair: String = if (target.hairColor == HairColor.BLOND) "les cheveux blonds" else "les cheveux bruns"
    val glasses: String = if (target.hasGlasses) "avec des lunettes" else "sans lunettes"
    val hat: String = if (target.hasHat) "avec un chapeau" else "sans chapeau"
    return "$subject a $hair, $glasses et $hat"
  }
}
