package com.orthophonie.app.domain.usecase

import com.orthophonie.app.data.lexicon.BuiltInLexiconCatalog
import com.orthophonie.app.domain.model.CalibrationId
import com.orthophonie.app.domain.model.CarryoverPromptCatalog
import com.orthophonie.app.domain.model.CarryoverPromptId
import com.orthophonie.app.domain.model.DesignIssue
import com.orthophonie.app.domain.model.DesignPrincipleId
import com.orthophonie.app.domain.model.IcfDimension
import com.orthophonie.app.domain.model.InteractionPrimitive
import com.orthophonie.app.domain.model.InteractionTier
import com.orthophonie.app.domain.model.LearningPhase
import com.orthophonie.app.domain.model.LexiconSessionState
import com.orthophonie.app.domain.model.LexiconStepType
import com.orthophonie.app.domain.model.LexiconTheme
import com.orthophonie.app.domain.model.LexiconThemeId
import com.orthophonie.app.domain.model.LexiconWord
import com.orthophonie.app.domain.model.LexiconWordId
import com.orthophonie.app.domain.model.PillarId
import com.orthophonie.app.domain.model.TargetId
import com.orthophonie.app.domain.model.VerificationStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class LexiconSessionEngineTest {
  @Test
  fun builtInCatalog_containsHygieneAndAnimalsThemesWithSixWordsEach() {
    val themes = BuiltInLexiconCatalog.getThemes()
    assertEquals(2, themes.size)

    val hygiene = BuiltInLexiconCatalog.getTheme(LexiconThemeId.HYGIENE)
    val animals = BuiltInLexiconCatalog.getTheme(LexiconThemeId.ANIMALS)
    assertNotNull(hygiene)
    assertNotNull(animals)
    assertEquals(6, hygiene!!.words.size)
    assertEquals(6, animals!!.words.size)
    assertTrue(hygiene.words.all { it.themeId == LexiconThemeId.HYGIENE })
    assertTrue(animals.words.all { it.themeId == LexiconThemeId.ANIMALS })
  }

  @Test
  fun createSession_coversAllWordsAndFollowsMatchToSelectProgression() {
    val hygiene = BuiltInLexiconCatalog.getTheme(LexiconThemeId.HYGIENE)!!
    val session = LexiconSessionEngine.createSession(hygiene, Random(1234))

    assertEquals(LexiconThemeId.HYGIENE, session.themeId)
    assertEquals(6, session.rounds.size)
    assertEquals(0, session.currentRoundIndex)
    assertFalse(session.isSessionFinished)

    // Three new words, then the same three re-checked in the order first seen.
    assertEquals(session.practicedWordIds.take(3) + session.practicedWordIds.take(3), session.practicedWordIds)

    // Step progression moves from Match -> Select (word+audio) -> Select (audio) -> Select (written word).
    assertEquals(
      listOf(
        LexiconStepType.MATCH_IDENTICAL,
        LexiconStepType.MATCH_IDENTICAL,
        LexiconStepType.SELECT_PICTURE_FROM_AUDIO_AND_WORD,
        LexiconStepType.SELECT_PICTURE_FROM_AUDIO,
        LexiconStepType.SELECT_PICTURE_FROM_AUDIO,
        LexiconStepType.SELECT_WORD_FROM_PICTURE,
      ),
      session.rounds.map { it.prompt.stepType },
    )

    session.rounds.forEach { round ->
      val optionIds = round.options.map { it.wordId }
      assertEquals(round.prompt.stepType.optionCount, optionIds.size)
      assertEquals(optionIds.size, optionIds.distinct().size)
      assertTrue(round.prompt.targetWordId in optionIds)

      val metadata = round.prompt.metadata
      assertEquals(PillarId.LEXICON, metadata.pillarId)
      assertEquals(round.prompt.stepType.targetId, metadata.targetId)
      assertEquals(InteractionTier.INDEPENDENT_APP_VERIFIABLE, metadata.interactionTier)
      assertEquals(InteractionPrimitive.RECEPTIVE_CHOICE, metadata.primitiveId)
      assertEquals(round.prompt.stepType.learningPhase, metadata.learningPhase)
      assertTrue(DesignPrincipleId.SCAFFOLDING_FADING in metadata.designPrincipleIds)
      assertEquals(VerificationStatus.CLINICALLY_VERIFIED, metadata.verificationStatus)
      assertTrue(IcfDimension.ACTIVITIES_PARTICIPATION in metadata.icfDimensions)
      assertTrue(metadata.sourceRefs.containsAll(listOf("SRC-BUCKLEY", "SRC-RONDAL-2013")))
      if (round.prompt.stepType == LexiconStepType.SELECT_PICTURE_FROM_AUDIO) {
        assertTrue(DesignIssue.AUDIO_ONLY_PROMPT_RISK in metadata.knownDesignIssues)
      } else {
        assertFalse(DesignIssue.AUDIO_ONLY_PROMPT_RISK in metadata.knownDesignIssues)
      }
    }
    assertEquals(
      TargetId.LEXICAL_MATCHING,
      session.rounds
        .first()
        .prompt.metadata.targetId,
    )
    assertEquals(
      LearningPhase.ACQUISITION,
      session.rounds
        .first()
        .prompt.metadata.learningPhase,
    )
    assertEquals(
      LearningPhase.CONSOLIDATION,
      session.rounds
        .last()
        .prompt.metadata.learningPhase,
    )
  }

  @Test
  fun createSession_declaresTransferBridgeMetadataForBothThemes() {
    listOf(LexiconThemeId.HYGIENE, LexiconThemeId.ANIMALS).forEach { themeId ->
      val theme = BuiltInLexiconCatalog.getTheme(themeId)!!
      val session = LexiconSessionEngine.createSession(theme, Random(1234))
      session.rounds.forEach { round ->
        val metadata = round.prompt.metadata
        assertTrue(DesignPrincipleId.TRANSFER_CO_ENGAGEMENT in metadata.designPrincipleIds)
        assertTrue(CalibrationId.DS_PARTNER_GENERALIZATION_BRIDGE in metadata.calibrationIds)
        assertFalse(DesignIssue.NO_TRANSFER_BRIDGE in metadata.knownDesignIssues)
        assertFalse(DesignIssue.UNINFORMATIVE_FEEDBACK in metadata.knownDesignIssues)
        val prompt = CarryoverPromptCatalog.findById(metadata.generalizationPromptId)
        assertNotNull(prompt)
        assertEquals(themeId, prompt!!.themeId)
        assertTrue(metadata.targetId in prompt.targetIds)
      }
    }
    val animals = BuiltInLexiconCatalog.getTheme(LexiconThemeId.ANIMALS)!!
    val animalsSession = LexiconSessionEngine.createSession(animals, Random(1234))
    assertTrue(
      animalsSession.rounds.all {
        it.prompt.metadata.generalizationPromptId == CarryoverPromptId.ANIMALS_SHARED_LOOKING.ontologyId
      },
    )
  }

  @Test
  fun submitAnswer_eliminatesDistractorAndCompletesOnTarget() {
    val animals = BuiltInLexiconCatalog.getTheme(LexiconThemeId.ANIMALS)!!
    val initial = LexiconSessionEngine.createSession(animals, Random(99))
    val round = initial.currentRound!!
    val target = round.prompt.targetWordId
    val distractor = round.options.first { it.wordId != target }.wordId

    val wrongResult = LexiconSessionEngine.submitAnswer(initial, distractor)
    assertFalse(wrongResult.isCorrect)
    assertFalse(wrongResult.wasIgnored)
    val afterWrongRound = wrongResult.state.currentRound!!
    assertFalse(afterWrongRound.isCompleted)
    assertTrue(afterWrongRound.hadIncorrectAttempt)
    assertTrue(distractor in afterWrongRound.eliminatedOptionIds)

    // Re-tapping an eliminated distractor is ignored.
    val repeatWrong = LexiconSessionEngine.submitAnswer(wrongResult.state, distractor)
    assertTrue(repeatWrong.wasIgnored)

    // Tapping the target completes the round.
    val rightResult = LexiconSessionEngine.submitAnswer(wrongResult.state, target)
    assertTrue(rightResult.isCorrect)
    assertFalse(rightResult.wasIgnored)
    assertTrue(rightResult.state.currentRound!!.isCompleted)
  }

  @Test
  fun advanceToNextRound_requiresCompletionAndFinishesAfterFinalRound() {
    val hygiene = BuiltInLexiconCatalog.getTheme(LexiconThemeId.HYGIENE)!!
    var state = LexiconSessionEngine.createSession(hygiene, Random(7))

    // Cannot skip an incomplete round.
    val skipped = LexiconSessionEngine.advanceToNextRound(state)
    assertEquals(0, skipped.currentRoundIndex)

    repeat(state.rounds.size) { index ->
      val target = state.currentRound!!.prompt.targetWordId
      state = LexiconSessionEngine.submitAnswer(state, target).state
      assertEquals(index + 1, state.completedCount)
      state = LexiconSessionEngine.advanceToNextRound(state)
    }

    assertTrue(state.isSessionFinished)
    assertEquals(null, state.currentRound)
  }

  @Test
  fun createSession_reChecksEarlierWordsWithoutBackToBackRepeats() {
    val hygiene = BuiltInLexiconCatalog.getTheme(LexiconThemeId.HYGIENE)!!
    val expectedNewWords = mapOf(1 to 1, 2 to 2, 3 to 2, 4 to 2, 5 to 3, 6 to 3)

    expectedNewWords.forEach { (roundCount, newWords) ->
      val targets =
        LexiconSessionEngine
          .createSession(hygiene, Random(3), SessionConfig(roundCount = roundCount))
          .practicedWordIds
      assertEquals(newWords, LexiconSessionEngine.newWordCount(roundCount))
      assertEquals(newWords, targets.distinct().size)
      assertTrue(targets.zipWithNext().none { (previous, next) -> previous == next })
    }
  }

  @Test
  fun reCheck_keepsWrittenWordAndAudioOnlyForMissedWords() {
    val hygiene = BuiltInLexiconCatalog.getTheme(LexiconThemeId.HYGIENE)!!
    var state = LexiconSessionEngine.createSession(hygiene, Random(5))

    // One miss on the first word: below the step-down threshold.
    val first = state.currentRound!!
    val wrong = first.options.first { it.wordId != first.prompt.targetWordId }.wordId
    state = LexiconSessionEngine.submitAnswer(state, wrong).state
    repeat(3) { state = LexiconSessionEngine.advanceToNextRound(completeCurrentRound(state)) }

    val missedReCheck = state.currentRound!!
    assertEquals(first.prompt.targetWordId, missedReCheck.prompt.targetWordId)
    assertEquals(LexiconStepType.SELECT_PICTURE_FROM_AUDIO_AND_WORD, missedReCheck.prompt.stepType)
    assertFalse(state.stepDownState.isStepDownActive)

    // The next word was found first try, so it keeps the faded format.
    state = LexiconSessionEngine.advanceToNextRound(completeCurrentRound(state))
    assertEquals(LexiconStepType.SELECT_PICTURE_FROM_AUDIO, state.currentRound!!.prompt.stepType)
  }

  @Test(expected = IllegalArgumentException::class)
  fun createSession_rejectsThemeWithFewerThanFourWords() {
    val tinyTheme =
      LexiconTheme(
        id = LexiconThemeId.HYGIENE,
        words =
          listOf(
            LexiconWord(LexiconWordId.SOAP),
            LexiconWord(LexiconWordId.WATER),
            LexiconWord(LexiconWordId.TOWEL),
          ),
      )
    LexiconSessionEngine.createSession(tinyTheme)
  }

  @Test
  fun createSession_scalesStepProgressionForPresetRoundCounts() {
    val hygiene = BuiltInLexiconCatalog.getTheme(LexiconThemeId.HYGIENE)!!

    val threeRounds = LexiconSessionEngine.createSession(hygiene, Random(1), SessionConfig(roundCount = 3))
    assertEquals(
      listOf(
        LexiconStepType.MATCH_IDENTICAL,
        LexiconStepType.SELECT_PICTURE_FROM_AUDIO_AND_WORD,
        LexiconStepType.SELECT_WORD_FROM_PICTURE,
      ),
      threeRounds.rounds.map { it.prompt.stepType },
    )

    val fourRounds = LexiconSessionEngine.createSession(hygiene, Random(1), SessionConfig(roundCount = 4))
    assertEquals(
      listOf(
        LexiconStepType.MATCH_IDENTICAL,
        LexiconStepType.MATCH_IDENTICAL,
        LexiconStepType.SELECT_PICTURE_FROM_AUDIO,
        LexiconStepType.SELECT_WORD_FROM_PICTURE,
      ),
      fourRounds.rounds.map { it.prompt.stepType },
    )

    val sixRounds = LexiconSessionEngine.createSession(hygiene, Random(1), SessionConfig(roundCount = 6))
    assertEquals(
      listOf(
        LexiconStepType.MATCH_IDENTICAL,
        LexiconStepType.MATCH_IDENTICAL,
        LexiconStepType.SELECT_PICTURE_FROM_AUDIO_AND_WORD,
        LexiconStepType.SELECT_PICTURE_FROM_AUDIO,
        LexiconStepType.SELECT_PICTURE_FROM_AUDIO,
        LexiconStepType.SELECT_WORD_FROM_PICTURE,
      ),
      sixRounds.rounds.map { it.prompt.stepType },
    )
  }

  @Test(expected = IllegalArgumentException::class)
  fun createSession_rejectsRoundCountLargerThanThemeWordCount() {
    val hygiene = BuiltInLexiconCatalog.getTheme(LexiconThemeId.HYGIENE)!!
    LexiconSessionEngine.createSession(hygiene, sessionConfig = SessionConfig(roundCount = 7))
  }

  @Test
  fun stepDown_downgradesNextRoundOneNotchAndLeavesMatchIdenticalUnchanged() {
    val hygiene = BuiltInLexiconCatalog.getTheme(LexiconThemeId.HYGIENE)!!

    // MATCH_IDENTICAL next round is a no-op.
    var matchState = LexiconSessionEngine.createSession(hygiene, Random(10))
    matchState = triggerStepDownOnCurrentRound(matchState)
    matchState = completeCurrentRound(matchState)
    matchState = LexiconSessionEngine.advanceToNextRound(matchState)
    assertEquals(LexiconStepType.MATCH_IDENTICAL, matchState.currentRound!!.prompt.stepType)
    assertFalse(matchState.currentRound!!.isStepDownApplied)

    // SELECT_PICTURE_FROM_AUDIO_AND_WORD -> MATCH_IDENTICAL.
    matchState = triggerStepDownOnCurrentRound(matchState)
    matchState = completeCurrentRound(matchState)
    matchState = LexiconSessionEngine.advanceToNextRound(matchState)
    assertEquals(LexiconStepType.MATCH_IDENTICAL, matchState.currentRound!!.prompt.stepType)
    assertTrue(matchState.currentRound!!.isStepDownApplied)
    assertTrue(matchState.currentRound!!.options.all { it.showPicture && it.showWrittenWord })

    // SELECT_PICTURE_FROM_AUDIO -> SELECT_PICTURE_FROM_AUDIO_AND_WORD (4 -> 3 options, clears audio-only risk).
    var audioState = LexiconSessionEngine.createSession(hygiene, Random(11))
    repeat(2) { audioState = LexiconSessionEngine.advanceToNextRound(completeCurrentRound(audioState)) }
    audioState = triggerStepDownOnCurrentRound(audioState)
    audioState = completeCurrentRound(audioState)
    audioState = LexiconSessionEngine.advanceToNextRound(audioState)
    val downgradedAudio = audioState.currentRound!!
    assertEquals(LexiconStepType.SELECT_PICTURE_FROM_AUDIO_AND_WORD, downgradedAudio.prompt.stepType)
    assertTrue(downgradedAudio.isStepDownApplied)
    assertEquals(3, downgradedAudio.options.size)
    assertTrue(downgradedAudio.prompt.targetWordId in downgradedAudio.options.map { it.wordId })
    assertFalse(DesignIssue.AUDIO_ONLY_PROMPT_RISK in downgradedAudio.prompt.metadata.knownDesignIssues)

    // SELECT_WORD_FROM_PICTURE -> SELECT_PICTURE_FROM_AUDIO_AND_WORD.
    var wordState = LexiconSessionEngine.createSession(hygiene, Random(12))
    repeat(4) { wordState = LexiconSessionEngine.advanceToNextRound(completeCurrentRound(wordState)) }
    wordState = triggerStepDownOnCurrentRound(wordState)
    wordState = completeCurrentRound(wordState)
    wordState = LexiconSessionEngine.advanceToNextRound(wordState)
    val downgradedWord = wordState.currentRound!!
    assertEquals(LexiconStepType.SELECT_PICTURE_FROM_AUDIO_AND_WORD, downgradedWord.prompt.stepType)
    assertTrue(downgradedWord.isStepDownApplied)
    assertTrue(downgradedWord.options.all { it.showPicture && !it.showWrittenWord })
  }

  @Test
  fun reChecks_showTheAlternateExemplarOnlyForWordsNotMissed() {
    val hygiene = BuiltInLexiconCatalog.getTheme(LexiconThemeId.HYGIENE)!!
    AVAILABLE_ROUND_COUNTS.forEach { roundCount ->
      val session =
        LexiconSessionEngine.createSession(hygiene, Random(20), SessionConfig(roundCount = roundCount))
      val newWords = LexiconSessionEngine.newWordCount(roundCount)
      assertEquals(
        List(roundCount) { it >= newWords },
        session.rounds.map { it.showsAlternateExemplar },
      )
      session.rounds.forEach {
        assertFalse(DesignIssue.FIXED_STIMULI_NO_VARIABILITY in it.prompt.metadata.knownDesignIssues)
      }
    }

    // Round 4 re-checks the word missed in round 1.
    var state = LexiconSessionEngine.createSession(hygiene, Random(21))
    val wrong = state.currentRound!!.options.first { it.wordId != state.currentRound!!.prompt.targetWordId }
    state = LexiconSessionEngine.submitAnswer(state, wrong.wordId).state
    repeat(3) { state = LexiconSessionEngine.advanceToNextRound(completeCurrentRound(state)) }
    assertFalse(state.currentRound!!.showsAlternateExemplar)
  }

  private fun triggerStepDownOnCurrentRound(state: LexiconSessionState) =
    generateSequence(state) { current ->
      val round = current.currentRound!!
      val wrong =
        round.options.first {
          it.wordId != round.prompt.targetWordId && it.wordId !in round.eliminatedOptionIds
        }
      LexiconSessionEngine.submitAnswer(current, wrong.wordId).state
    }.drop(state.sessionConfig.stepDownErrorThreshold).first()

  private fun completeCurrentRound(state: LexiconSessionState) =
    LexiconSessionEngine.submitAnswer(state, state.currentRound!!.prompt.targetWordId).state
}
