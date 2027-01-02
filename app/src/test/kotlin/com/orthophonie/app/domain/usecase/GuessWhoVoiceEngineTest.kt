package com.orthophonie.app.domain.usecase

import com.orthophonie.app.data.guesswho.BuiltInGuessWhoCatalog
import com.orthophonie.app.domain.model.CharacterGender
import com.orthophonie.app.domain.model.DesignIssue
import com.orthophonie.app.domain.model.GuessWhoCharacter
import com.orthophonie.app.domain.model.GuessWhoCharacterId
import com.orthophonie.app.domain.model.HairColor
import com.orthophonie.app.domain.model.InteractionTier
import com.orthophonie.app.domain.model.LearningPhase
import com.orthophonie.app.domain.model.PillarId
import com.orthophonie.app.domain.model.TargetId
import com.orthophonie.app.domain.model.VerificationStatus
import com.orthophonie.app.domain.model.VoiceCheckResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class GuessWhoVoiceEngineTest {
  private val characters = BuiltInGuessWhoCatalog.getCharacters()

  private fun character(id: GuessWhoCharacterId): GuessWhoCharacter = characters.first { it.id == id }

  @Test
  fun createSession_buildsSixRoundsWithDraftSensorGatedMetadata() {
    val session = GuessWhoVoiceEngine.createSession(characters, Random(1234))

    assertEquals(6, session.rounds.size)
    assertEquals(0, session.currentRoundIndex)
    assertFalse(session.isSessionFinished)
    session.rounds.forEach { round ->
      assertEquals(PillarId.MORPHOSYNTAX, round.metadata.pillarId)
      assertEquals(TargetId.EXPRESSIVE_VOICE_DESCRIPTION, round.metadata.targetId)
      assertEquals(InteractionTier.FUTURE_SENSOR_GATED, round.metadata.interactionTier)
      assertNull(round.metadata.primitiveId)
      assertEquals(LearningPhase.GENERALIZATION, round.metadata.learningPhase)
      assertTrue(DesignIssue.SENSORY_CLUTTER in round.metadata.knownDesignIssues)
      assertFalse(DesignIssue.SHORT_TERM_FLUENCY_TRAP in round.metadata.knownDesignIssues)
      assertEquals(VerificationStatus.DRAFT, round.metadata.verificationStatus)
      assertTrue(round.targetCharacter in round.candidates)
    }
  }

  @Test
  fun parseTraits_handlesAccentsSynonymsAndFrenchNegations() {
    val positive = GuessWhoVoiceEngine.parseTraits("C’est une fille châtain avec des lunettes et une casquette !")
    assertEquals(CharacterGender.FEMININE, positive.gender)
    assertEquals(HairColor.BROWN, positive.hairColor)
    assertEquals(true, positive.hasGlasses)
    assertEquals(true, positive.hasHat)
    assertFalse(positive.hasContradiction)

    val negated = GuessWhoVoiceEngine.parseTraits("Il a les cheveux blonds, pas de lunettes et sans chapeau")
    assertEquals(CharacterGender.MASCULINE, negated.gender)
    assertEquals(HairColor.BLOND, negated.hairColor)
    assertEquals(false, negated.hasGlasses)
    assertEquals(false, negated.hasHat)
    assertFalse(negated.hasContradiction)

    val neither = GuessWhoVoiceEngine.parseTraits("Elle n’a ni lunettes ni chapeau")
    assertEquals(CharacterGender.FEMININE, neither.gender)
    assertNull(neither.hairColor)
    assertEquals(false, neither.hasGlasses)
    assertEquals(false, neither.hasHat)
    assertFalse(neither.hasContradiction)

    val mixedNegation = GuessWhoVoiceEngine.parseTraits("Il porte un chapeau mais pas de lunettes")
    assertEquals(CharacterGender.MASCULINE, mixedNegation.gender)
    assertEquals(false, mixedNegation.hasGlasses)
    assertEquals(true, mixedNegation.hasHat)
    assertFalse(mixedNegation.hasContradiction)

    val contradiction = GuessWhoVoiceEngine.parseTraits("Il porte des lunettes sans lunettes")
    assertTrue(contradiction.hasContradiction)

    val noTrait = GuessWhoVoiceEngine.parseTraits("bonjour ça va bien")
    assertFalse(noTrait.hasAnyTrait)
  }

  @Test
  fun evaluateTranscript_detectsUniqueAmbiguousMismatchContradictionAndEmpty() {
    val emma = character(GuessWhoCharacterId.EMMA) // F, BLOND, glasses=true, hat=false
    val jade = character(GuessWhoCharacterId.JADE) // F, BLOND, glasses=false, hat=false
    val claire = character(GuessWhoCharacterId.CLAIRE) // F, BROWN, glasses=true, hat=true
    val noah = character(GuessWhoCharacterId.NOAH) // M, BROWN, glasses=true, hat=false
    val board = listOf(emma, jade, claire, noah)

    assertEquals(VoiceCheckResult.Empty, GuessWhoVoiceEngine.evaluateTranscript("   ", emma, board))

    assertTrue(GuessWhoVoiceEngine.evaluateTranscript("bonjour", emma, board) is VoiceCheckResult.NoTraitsRecognized)

    assertTrue(
      GuessWhoVoiceEngine.evaluateTranscript("il et elle portent un chapeau", emma, board)
        is VoiceCheckResult.Contradiction,
    )

    val mismatch = GuessWhoVoiceEngine.evaluateTranscript("il porte des lunettes", emma, board)
    assertTrue(mismatch is VoiceCheckResult.DoesNotMatchTarget)
    assertEquals(
      setOf(GuessWhoCharacterId.NOAH),
      (mismatch as VoiceCheckResult.DoesNotMatchTarget).matchingCharacterIds,
    )

    val ambiguous = GuessWhoVoiceEngine.evaluateTranscript("elle porte des lunettes", emma, board)
    assertTrue(ambiguous is VoiceCheckResult.Ambiguous)
    assertEquals(
      setOf(GuessWhoCharacterId.EMMA, GuessWhoCharacterId.CLAIRE),
      (ambiguous as VoiceCheckResult.Ambiguous).matchingCharacterIds,
    )

    val unique = GuessWhoVoiceEngine.evaluateTranscript("elle a les cheveux blonds et des lunettes", emma, board)
    assertTrue(unique is VoiceCheckResult.UniqueMatch)
    assertEquals(GuessWhoCharacterId.EMMA, (unique as VoiceCheckResult.UniqueMatch).characterId)

    val uniqueNegation = GuessWhoVoiceEngine.evaluateTranscript("elle porte des lunettes sans chapeau", emma, board)
    assertTrue(uniqueNegation is VoiceCheckResult.UniqueMatch)
    assertEquals(GuessWhoCharacterId.EMMA, (uniqueNegation as VoiceCheckResult.UniqueMatch).characterId)
  }

  @Test
  fun submitAndAdvance_allowsSkippingUnmatchedRoundsAndCapsTranscriptLength() {
    var state = GuessWhoVoiceEngine.createSession(characters, Random(7))
    val veryLongText = "bonjour ".repeat(80)

    val miss = GuessWhoVoiceEngine.submitTranscript(state, veryLongText)
    assertFalse(miss.isUniqueSuccess)
    assertFalse(miss.wasIgnored)
    assertEquals(
      GuessWhoVoiceEngine.MAX_TRANSCRIPT_LENGTH,
      miss.state.currentRound!!
        .lastTranscript!!
        .length,
    )
    assertFalse(miss.state.currentRound!!.isCompleted)
    assertTrue(miss.state.currentRound!!.hadIncorrectAttempt)

    // Even when incomplete, prototype lets user advance so ASR issues never block progress.
    state = GuessWhoVoiceEngine.advanceToNextRound(miss.state)
    assertEquals(1, state.currentRoundIndex)
    assertEquals(0, state.completedCount)
    assertFalse(state.currentRound!!.hadIncorrectAttempt)

    // Complete remaining rounds with full spoken descriptions.
    while (!state.isSessionFinished) {
      val current = state.currentRound!!
      val text = spokenDescriptionFor(current.targetCharacter)
      val submit = GuessWhoVoiceEngine.submitTranscript(state, text)
      assertTrue(submit.isUniqueSuccess)
      state = GuessWhoVoiceEngine.advanceToNextRound(submit.state)
    }

    assertTrue(state.isSessionFinished)
    assertEquals(5, state.completedCount)
  }

  @Test
  fun submitTranscript_silenceIsNotCountedAsAFailedAttempt() {
    val session = GuessWhoVoiceEngine.createSession(characters, Random(7))

    val round = GuessWhoVoiceEngine.submitTranscript(session, "   ").state.currentRound!!

    assertFalse(round.hadIncorrectAttempt)
  }

  private fun spokenDescriptionFor(target: GuessWhoCharacter): String {
    val subject = if (target.gender == CharacterGender.MASCULINE) "il" else "elle"
    val hair = if (target.hairColor == HairColor.BLOND) "les cheveux blonds" else "les cheveux bruns"
    val glasses = if (target.hasGlasses) "avec des lunettes" else "sans lunettes"
    val hat = if (target.hasHat) "avec un chapeau" else "sans chapeau"
    return "$subject a $hair, $glasses et $hat"
  }
}
