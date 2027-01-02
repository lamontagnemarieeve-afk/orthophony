package com.orthophonie.app.ui

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import com.orthophonie.app.R
import com.orthophonie.app.data.guesswho.BuiltInGuessWhoCatalog
import com.orthophonie.app.data.lexicon.BuiltInLexiconCatalog
import com.orthophonie.app.domain.model.LexiconWordId
import com.orthophonie.app.domain.model.MemorySpanSessionState
import com.orthophonie.app.domain.model.PillarId
import com.orthophonie.app.domain.morphosyntax.FrenchMorphosyntaxPack
import com.orthophonie.app.domain.usecase.MemorySpanSessionEngine
import com.orthophonie.app.domain.usecase.SessionConfig
import com.orthophonie.app.ui.audio.NoOpSpeechPrompter
import com.orthophonie.app.ui.audio.NoOpSpeechRecognizerClient
import com.orthophonie.app.ui.audio.SpeechPrompter
import com.orthophonie.app.ui.components.CARRYOVER_CARD_TAG
import com.orthophonie.app.ui.lexicon.LexiconResourceMapper
import com.orthophonie.app.ui.screens.EXERCISES_OPEN_MEMORY_TAG
import com.orthophonie.app.ui.screens.ExercisesScreen
import com.orthophonie.app.ui.screens.ExercisesViewModel
import com.orthophonie.app.ui.screens.memory.MEMORY_FEEDBACK_REPLAY_TAG
import com.orthophonie.app.ui.screens.memory.MEMORY_LISTENING_TAG
import com.orthophonie.app.ui.screens.memory.MEMORY_LISTEN_BUTTON_TAG
import com.orthophonie.app.ui.screens.memory.MEMORY_NEXT_BUTTON_TAG
import com.orthophonie.app.ui.screens.memory.MEMORY_OPTION_TAG_PREFIX
import com.orthophonie.app.ui.screens.memory.MEMORY_REPLAY_BUTTON_TAG
import com.orthophonie.app.ui.screens.memory.MEMORY_SLOT_TAG_PREFIX
import com.orthophonie.app.ui.screens.memory.MEMORY_SUMMARY_TAG
import com.orthophonie.app.ui.screens.memory.MemorySpanSessionScreen
import com.orthophonie.app.ui.theme.AppTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import kotlin.random.Random

class MemorySpanExerciseScreenTest {
  @get:Rule
  val composeTestRule = createAndroidComposeRule<ComponentActivity>()

  private val exercisesViewModel = ExercisesViewModel()

  private var session by mutableStateOf(newSession())

  private fun newSession(): MemorySpanSessionState =
    MemorySpanSessionEngine.createSession(
      words = LexiconWordId.entries,
      random = Random(42),
      sessionConfig = SessionConfig(roundCount = 6),
    )

  private fun setSessionScreen(
    speechPrompter: SpeechPrompter,
    layoutType: ScreenLayoutType = ScreenLayoutType.COMPACT,
  ) {
    composeTestRule.setContent {
      AppTheme(layoutType = layoutType) {
        MemorySpanSessionScreen(
          sessionState = session,
          speechPrompter = speechPrompter,
          onSelectWord = { session = MemorySpanSessionEngine.submitSelection(session, it).state },
          onNextRound = { session = MemorySpanSessionEngine.advanceToNextRound(session) },
          onRestartSession = { session = newSession() },
          onNavigateBack = {},
        )
      }
    }
  }

  private fun option(wordId: LexiconWordId) = composeTestRule.onNodeWithTag("$MEMORY_OPTION_TAG_PREFIX${wordId.name}")

  private fun waitForTag(tag: String) {
    composeTestRule.waitUntil(timeoutMillis = 15_000) {
      composeTestRule.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
    }
  }

  private fun listen() {
    composeTestRule
      .onNodeWithTag(MEMORY_LISTEN_BUTTON_TAG)
      .performScrollTo()
      .assertHeightIsAtLeast(48.dp)
      .performClick()
    waitForTag(MEMORY_REPLAY_BUTTON_TAG)
  }

  @Test
  fun exercisesScreen_opensMemoryAndRecordsFirstTryResult() {
    val results = mutableListOf<Pair<PillarId, Boolean>>()
    composeTestRule.setContent {
      AppTheme(layoutType = ScreenLayoutType.COMPACT) {
        Box(modifier = Modifier.size(width = 412.dp, height = 915.dp)) {
          ExercisesScreen(
            catalogRepository = BuiltInLexiconCatalog,
            guessWhoCatalogRepository = BuiltInGuessWhoCatalog,
            morphosyntaxLanguagePack = FrenchMorphosyntaxPack,
            speechPrompter = NoOpSpeechPrompter,
            speechRecognizer = NoOpSpeechRecognizerClient,
            viewModel = exercisesViewModel,
            selectedRoundCount = 3,
            random = Random(42),
            onRoundEvaluated = { pillar, firstTry -> results += pillar to firstTry },
          )
        }
      }
    }
    // Same seed as the screen, so this mirrors its first round.
    val round =
      MemorySpanSessionEngine
        .createSession(LexiconWordId.entries, Random(42), SessionConfig(roundCount = 3))
        .currentRound!!

    composeTestRule.onNodeWithTag(EXERCISES_OPEN_MEMORY_TAG).performScrollTo().performClick()
    val progress = composeTestRule.activity.getString(R.string.memory_span_progress, 1, 3)
    composeTestRule.onNodeWithText(progress).assertIsDisplayed()
    listen()
    round.sequence.forEach { option(it).performScrollTo().performClick() }

    composeTestRule.onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo(1f / 3, 0f..1f))).assertExists()
    composeTestRule.runOnIdle {
      assertEquals(listOf(PillarId.VERBAL_WORKING_MEMORY to true), results)
    }
  }

  @Test
  fun memorySession_keepsCorrectTapsOnErrorAndEndsWithCaregiverCardOnTablet() {
    setSessionScreen(NoOpSpeechPrompter, ScreenLayoutType.EXPANDED)
    val sequence = session.currentRound!!.sequence

    listen()
    option(sequence[0]).performScrollTo().performClick()
    option(sequence[0]).assertIsNotEnabled()
    composeTestRule.runOnIdle { assertEquals(1, session.currentRound!!.placedCount) }
    composeTestRule.onNodeWithTag(MEMORY_REPLAY_BUTTON_TAG).performScrollTo().performClick()
    waitForTag(MEMORY_REPLAY_BUTTON_TAG)
    composeTestRule.runOnIdle {
      assertEquals(1, session.currentRound!!.placedCount)
      assertEquals(0, session.currentRound!!.incorrectAttemptCount)
    }
    option(sequence[1]).performScrollTo().performClick()
    composeTestRule.onNodeWithTag("${MEMORY_SLOT_TAG_PREFIX}2").assertIsDisplayed()

    repeat(session.rounds.size) { index ->
      if (index > 0) {
        listen()
        val round = session.currentRound!!
        // A wrong first tap: feedback names the position and an extra card is disabled.
        val wrong = round.options.firstOrNull { it !in round.sequence } ?: round.sequence[1]
        option(wrong).performScrollTo().performClick()
        val retry = composeTestRule.activity.getString(R.string.memory_span_retry_first)
        composeTestRule.onNodeWithText(retry).performScrollTo().assertIsDisplayed()
        if (wrong !in round.sequence) option(wrong).assertIsNotEnabled()
        round.sequence.forEach { option(it).performScrollTo().performClick() }
      }
      composeTestRule
        .onNodeWithTag(MEMORY_NEXT_BUTTON_TAG)
        .performScrollTo()
        .assertHeightIsAtLeast(48.dp)
        .performClick()
    }

    composeTestRule.onNodeWithTag(MEMORY_SUMMARY_TAG).performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag(CARRYOVER_CARD_TAG).performScrollTo().assertIsDisplayed()
  }

  @Test
  fun memorySession_doesNotMoveTheCardsWhileAnswering() {
    setSessionScreen(NoOpSpeechPrompter)
    val sequence = session.currentRound!!.sequence
    listen()

    // Measured from the first slot, so scrolling to a card does not count as movement.
    fun cardOffsets() =
      session.currentRound!!.options.map {
        option(it).fetchSemanticsNode().positionInRoot.y -
          composeTestRule
            .onNodeWithTag("${MEMORY_SLOT_TAG_PREFIX}1")
            .fetchSemanticsNode()
            .positionInRoot.y
      }

    val before = cardOffsets()
    option(sequence[1]).performScrollTo().performClick()
    composeTestRule.runOnIdle {}
    assertEquals(before, cardOffsets())
    sequence.forEach { option(it).performScrollTo().performClick() }
    composeTestRule.runOnIdle {}
    assertEquals(before, cardOffsets())
  }

  @Test
  fun memorySession_speaksFeedbackAndRepeatsItOnRequestOnly() {
    val spoken = mutableListOf<String>()
    val recordingPrompter =
      object : SpeechPrompter {
        override val isAvailable = true

        override fun speak(text: String) {
          spoken += text
        }
      }
    setSessionScreen(recordingPrompter)
    val sequence = session.currentRound!!.sequence
    val retry = composeTestRule.activity.getString(R.string.memory_span_retry_first)

    listen()
    option(sequence[1]).performScrollTo().performClick()
    composeTestRule.runOnIdle { assertEquals(retry, spoken.last()) }
    composeTestRule.onNodeWithTag(MEMORY_REPLAY_BUTTON_TAG).performScrollTo().performClick()
    waitForTag(MEMORY_REPLAY_BUTTON_TAG)
    composeTestRule.runOnIdle { assertEquals(1, spoken.count { it == retry }) }
    composeTestRule.onNodeWithTag(MEMORY_FEEDBACK_REPLAY_TAG).performScrollTo().performClick()
    composeTestRule.runOnIdle { assertEquals(2, spoken.count { it == retry }) }

    sequence.forEach { option(it).performScrollTo().performClick() }
    val words =
      sequence.joinToString {
        composeTestRule.activity.getString(LexiconResourceMapper.wordResources(it).labelRes)
      }
    val success = composeTestRule.activity.getString(R.string.memory_span_success, words)
    composeTestRule.runOnIdle { assertEquals(success, spoken.last()) }
  }

  @Test
  fun memorySession_showsNoCardsUntilEveryWordIsSaid() {
    val pending = mutableListOf<(Boolean) -> Unit>()
    val slowPrompter =
      object : SpeechPrompter {
        override val isAvailable = true

        override fun speak(text: String) = Unit

        override fun speak(
          text: String,
          onFinished: (Boolean) -> Unit,
        ) {
          pending += onFinished
        }
      }
    setSessionScreen(slowPrompter)
    val sequence = session.currentRound!!.sequence

    composeTestRule.onNodeWithTag(MEMORY_LISTEN_BUTTON_TAG).performClick()
    composeTestRule.onNodeWithTag(MEMORY_LISTENING_TAG).assertIsDisplayed()
    sequence.indices.forEach { index ->
      composeTestRule.waitUntil(timeoutMillis = 5_000) { pending.size == index + 1 }
      option(sequence[0]).assertDoesNotExist()
      composeTestRule.runOnIdle { pending[index](true) }
    }

    waitForTag(MEMORY_REPLAY_BUTTON_TAG)
    option(sequence[0]).performScrollTo().assertIsDisplayed()
  }

  @Test
  fun memorySession_isBlockedWithoutFrenchVoice() {
    val unavailablePrompter =
      object : SpeechPrompter {
        override val isAvailable = false

        override fun speak(text: String) = Unit
      }
    setSessionScreen(unavailablePrompter)

    val message = composeTestRule.activity.getString(R.string.memory_span_no_voice)
    composeTestRule.onNodeWithText(message).assertIsDisplayed()
    composeTestRule.onNodeWithTag(MEMORY_LISTEN_BUTTON_TAG).assertDoesNotExist()
  }
}
