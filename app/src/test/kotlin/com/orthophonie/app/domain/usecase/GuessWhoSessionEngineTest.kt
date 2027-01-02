package com.orthophonie.app.domain.usecase

import com.orthophonie.app.data.guesswho.BuiltInGuessWhoCatalog
import com.orthophonie.app.domain.model.CalibrationId
import com.orthophonie.app.domain.model.CarryoverPromptCatalog
import com.orthophonie.app.domain.model.CarryoverPromptId
import com.orthophonie.app.domain.model.DesignIssue
import com.orthophonie.app.domain.model.DesignPrincipleId
import com.orthophonie.app.domain.model.GuessWhoStepType
import com.orthophonie.app.domain.model.IcfDimension
import com.orthophonie.app.domain.model.InteractionPrimitive
import com.orthophonie.app.domain.model.InteractionTier
import com.orthophonie.app.domain.model.LearningPhase
import com.orthophonie.app.domain.model.PillarId
import com.orthophonie.app.domain.model.SupportModality
import com.orthophonie.app.domain.model.TargetId
import com.orthophonie.app.domain.model.VerificationStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class GuessWhoSessionEngineTest {
  @Test
  fun builtInCatalog_containsEightCharactersWithBalancedUniqueCombinations() {
    val characters = BuiltInGuessWhoCatalog.getCharacters()
    assertEquals(8, characters.size)
    assertEquals(8, characters.map { it.id }.distinct().size)
    assertEquals(
      8,
      characters.map { Triple(it.gender, it.hasGlasses, it.hasHat) }.distinct().size,
    )
  }

  @Test
  fun createSession_followsIcwProgressionAndEveryRoundHasUniqueMatchingTarget() {
    val characters = BuiltInGuessWhoCatalog.getCharacters()
    val session = GuessWhoSessionEngine.createSession(characters, Random(1234))

    assertEquals(6, session.rounds.size)
    assertEquals(0, session.currentRoundIndex)
    assertFalse(session.isSessionFinished)
    assertEquals(
      6,
      session.targetCharacters
        .map { it.id }
        .distinct()
        .size,
    )

    assertEquals(
      listOf(
        GuessWhoStepType.ONE_TRAIT,
        GuessWhoStepType.ONE_TRAIT,
        GuessWhoStepType.TWO_TRAITS,
        GuessWhoStepType.TWO_TRAITS,
        GuessWhoStepType.THREE_TRAITS_WITH_NEGATION,
        GuessWhoStepType.THREE_TRAITS_WITH_NEGATION,
      ),
      session.rounds.map { it.prompt.stepType },
    )

    session.rounds.forEach { round ->
      val clue = round.prompt.clue
      val target = round.prompt.targetCharacter
      assertEquals(round.prompt.stepType.optionCount, round.options.size)
      assertEquals(
        round.options.size,
        round.options
          .map { it.id }
          .distinct()
          .size,
      )
      assertTrue(target in round.options)

      val matchingOptions = round.options.filter { clue.matches(it) }
      assertEquals(listOf(target), matchingOptions)

      val metadata = round.prompt.metadata
      assertEquals(PillarId.MORPHOSYNTAX, metadata.pillarId)
      assertEquals(TargetId.RECEPTIVE_ATTRIBUTE_IDENTIFICATION, metadata.targetId)
      assertEquals(InteractionTier.INDEPENDENT_APP_VERIFIABLE, metadata.interactionTier)
      assertEquals(InteractionPrimitive.RECEPTIVE_CHOICE, metadata.primitiveId)
      assertEquals(LearningPhase.ACQUISITION, metadata.learningPhase)
      assertFalse(DesignIssue.MISSING_DECLARED_MODALITY in metadata.knownDesignIssues)
      assertFalse(DesignIssue.SHORT_TERM_FLUENCY_TRAP in metadata.knownDesignIssues)
      assertEquals(VerificationStatus.CLINICALLY_VERIFIED, metadata.verificationStatus)
      assertTrue(IcfDimension.ACTIVITIES_PARTICIPATION in metadata.icfDimensions)
      assertTrue(
        metadata.modalityIds.containsAll(
          listOf(SupportModality.SPOKEN_AUDIO, SupportModality.ORTHOGRAPHIC_PRINT),
        ),
      )
      assertTrue(
        metadata.sourceRefs.containsAll(
          listOf("SRC-DERBYSHIRE", "SRC-RONDAL-2013", "SRC-BUCKLEY"),
        ),
      )
    }
  }

  @Test
  fun createSession_declaresTransferBridgeMetadataForEachStep() {
    val session = GuessWhoSessionEngine.createSession(BuiltInGuessWhoCatalog.getCharacters(), Random(1234))
    session.rounds.forEach { round ->
      val metadata = round.prompt.metadata
      assertFalse(DesignIssue.NO_TRANSFER_BRIDGE in metadata.knownDesignIssues)
      assertTrue(DesignPrincipleId.TRANSFER_CO_ENGAGEMENT in metadata.designPrincipleIds)
      assertTrue(CalibrationId.DS_PARTNER_GENERALIZATION_BRIDGE in metadata.calibrationIds)
      val expectedPrompt =
        if (round.prompt.stepType == GuessWhoStepType.THREE_TRAITS_WITH_NEGATION) {
          CarryoverPromptId.GUESS_WHO_NEGATION_PLAY
        } else {
          CarryoverPromptId.GUESS_WHO_ONE_CLUE_ROUTINE
        }
      assertEquals(expectedPrompt, CarryoverPromptCatalog.findById(metadata.generalizationPromptId))
    }
  }

  @Test
  fun submitAnswer_eliminatesDistractorAndCompletesOnTarget() {
    val characters = BuiltInGuessWhoCatalog.getCharacters()
    val initial = GuessWhoSessionEngine.createSession(characters, Random(99))
    val round = initial.currentRound!!
    val targetId = round.prompt.targetCharacter.id
    val distractorId = round.options.first { it.id != targetId }.id

    val wrongResult = GuessWhoSessionEngine.submitAnswer(initial, distractorId)
    assertFalse(wrongResult.isCorrect)
    assertFalse(wrongResult.wasIgnored)
    val afterWrong = wrongResult.state.currentRound!!
    assertFalse(afterWrong.isCompleted)
    assertTrue(afterWrong.hadIncorrectAttempt)
    assertTrue(distractorId in afterWrong.eliminatedCharacterIds)

    val repeatWrong = GuessWhoSessionEngine.submitAnswer(wrongResult.state, distractorId)
    assertTrue(repeatWrong.wasIgnored)

    val rightResult = GuessWhoSessionEngine.submitAnswer(wrongResult.state, targetId)
    assertTrue(rightResult.isCorrect)
    assertFalse(rightResult.wasIgnored)
    assertTrue(rightResult.state.currentRound!!.isCompleted)
  }

  @Test
  fun advanceToNextRound_requiresCompletionAndFinishesAfterFinalRound() {
    val characters = BuiltInGuessWhoCatalog.getCharacters()
    var state = GuessWhoSessionEngine.createSession(characters, Random(7))

    val skipped = GuessWhoSessionEngine.advanceToNextRound(state)
    assertEquals(0, skipped.currentRoundIndex)

    repeat(state.rounds.size) { index ->
      val targetId =
        state.currentRound!!
          .prompt.targetCharacter.id
      state = GuessWhoSessionEngine.submitAnswer(state, targetId).state
      assertEquals(index + 1, state.completedCount)
      state = GuessWhoSessionEngine.advanceToNextRound(state)
    }

    assertTrue(state.isSessionFinished)
    assertEquals(null, state.currentRound)
  }

  @Test(expected = IllegalArgumentException::class)
  fun createSession_rejectsFewerThanSixCharacters() {
    GuessWhoSessionEngine.createSession(BuiltInGuessWhoCatalog.getCharacters().take(5))
  }

  @Test
  fun createSession_scalesStepProgressionForPresetRoundCounts() {
    val characters = BuiltInGuessWhoCatalog.getCharacters()

    val threeRounds = GuessWhoSessionEngine.createSession(characters, Random(1), SessionConfig(roundCount = 3))
    assertEquals(
      listOf(
        GuessWhoStepType.ONE_TRAIT,
        GuessWhoStepType.TWO_TRAITS,
        GuessWhoStepType.THREE_TRAITS_WITH_NEGATION,
      ),
      threeRounds.rounds.map { it.prompt.stepType },
    )

    val fourRounds = GuessWhoSessionEngine.createSession(characters, Random(1), SessionConfig(roundCount = 4))
    assertEquals(
      listOf(
        GuessWhoStepType.ONE_TRAIT,
        GuessWhoStepType.ONE_TRAIT,
        GuessWhoStepType.TWO_TRAITS,
        GuessWhoStepType.THREE_TRAITS_WITH_NEGATION,
      ),
      fourRounds.rounds.map { it.prompt.stepType },
    )

    val sixRounds = GuessWhoSessionEngine.createSession(characters, Random(1), SessionConfig(roundCount = 6))
    assertEquals(
      listOf(
        GuessWhoStepType.ONE_TRAIT,
        GuessWhoStepType.ONE_TRAIT,
        GuessWhoStepType.TWO_TRAITS,
        GuessWhoStepType.TWO_TRAITS,
        GuessWhoStepType.THREE_TRAITS_WITH_NEGATION,
        GuessWhoStepType.THREE_TRAITS_WITH_NEGATION,
      ),
      sixRounds.rounds.map { it.prompt.stepType },
    )
  }

  @Test
  fun stepDown_swapsToPrecomputedSimplerFallbackRoundOneIcwEasier() {
    val characters = BuiltInGuessWhoCatalog.getCharacters()
    var state = GuessWhoSessionEngine.createSession(characters, Random(55))

    // Round 0 (ONE_TRAIT) -> no precomputed fallback.
    assertEquals(null, state.rounds[0].fallbackRound)
    // Round 2 (TWO_TRAITS) -> ONE_TRAIT fallback.
    assertEquals(
      GuessWhoStepType.ONE_TRAIT,
      state.rounds[2]
        .fallbackRound!!
        .prompt.stepType,
    )
    // Round 4 (THREE_TRAITS_WITH_NEGATION) -> TWO_TRAITS fallback.
    assertEquals(
      GuessWhoStepType.TWO_TRAITS,
      state.rounds[4]
        .fallbackRound!!
        .prompt.stepType,
    )

    // Complete round 0 cleanly, then trigger step-down on round 1.
    state =
      GuessWhoSessionEngine
        .submitAnswer(
          state,
          state.currentRound!!
            .prompt.targetCharacter.id,
        ).state
    state = GuessWhoSessionEngine.advanceToNextRound(state)
    val expectedFallbackTarget =
      state.rounds[2]
        .fallbackRound!!
        .prompt.targetCharacter

    repeat(2) {
      val round = state.currentRound!!
      val wrong =
        round.options.first {
          it.id != round.prompt.targetCharacter.id && it.id !in round.eliminatedCharacterIds
        }
      state = GuessWhoSessionEngine.submitAnswer(state, wrong.id).state
    }
    state =
      GuessWhoSessionEngine
        .submitAnswer(
          state,
          state.currentRound!!
            .prompt.targetCharacter.id,
        ).state
    state = GuessWhoSessionEngine.advanceToNextRound(state)

    val steppedDown = state.currentRound!!
    assertTrue(steppedDown.isStepDownApplied)
    assertEquals(GuessWhoStepType.ONE_TRAIT, steppedDown.prompt.stepType)
    assertEquals(expectedFallbackTarget, steppedDown.prompt.targetCharacter)
    assertEquals(
      listOf(expectedFallbackTarget),
      steppedDown.options.filter { steppedDown.prompt.clue.matches(it) },
    )
  }
}
