package com.orthophonie.app.ui

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import com.orthophonie.app.R
import com.orthophonie.app.data.guesswho.BuiltInGuessWhoCatalog
import com.orthophonie.app.data.lexicon.BuiltInLexiconCatalog
import com.orthophonie.app.domain.model.LexiconThemeId
import com.orthophonie.app.domain.morphosyntax.FrenchMorphosyntaxPack
import com.orthophonie.app.domain.usecase.LexiconSessionEngine
import com.orthophonie.app.ui.audio.NoOpSpeechPrompter
import com.orthophonie.app.ui.audio.NoOpSpeechRecognizerClient
import com.orthophonie.app.ui.audio.SpeechPrompter
import com.orthophonie.app.ui.components.CARRYOVER_CARD_TAG
import com.orthophonie.app.ui.components.CARRYOVER_SKIP_BUTTON_TAG
import com.orthophonie.app.ui.screens.EXERCISES_OPEN_LEXICON_TAG
import com.orthophonie.app.ui.screens.ExercisesScreen
import com.orthophonie.app.ui.screens.lexicon.LEXICON_LISTEN_BUTTON_TAG
import com.orthophonie.app.ui.screens.lexicon.LEXICON_NEXT_BUTTON_TAG
import com.orthophonie.app.ui.screens.lexicon.LEXICON_OPTION_TAG_PREFIX
import com.orthophonie.app.ui.screens.lexicon.LEXICON_SUMMARY_TAG
import com.orthophonie.app.ui.screens.lexicon.LexiconSessionScreen
import com.orthophonie.app.ui.theme.AppTheme
import org.junit.Rule
import org.junit.Test
import kotlin.random.Random

class LexiconExerciseScreenTest {
  @get:Rule
  val composeTestRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun exercisesScreen_opensHygieneThemeAndPlaysSessionOnCompactViewport() {
    composeTestRule.setContent {
      AppTheme(layoutType = ScreenLayoutType.COMPACT) {
        Box(modifier = Modifier.size(width = 412.dp, height = 915.dp)) {
          ExercisesScreen(
            catalogRepository = BuiltInLexiconCatalog,
            guessWhoCatalogRepository = BuiltInGuessWhoCatalog,
            morphosyntaxLanguagePack = FrenchMorphosyntaxPack,
            speechPrompter = NoOpSpeechPrompter,
            speechRecognizer = NoOpSpeechRecognizerClient,
            random = Random(42),
          )
        }
      }
    }

    composeTestRule
      .onNodeWithTag(EXERCISES_OPEN_LEXICON_TAG)
      .assertIsDisplayed()
      .assertHeightIsAtLeast(48.dp)
      .performClick()

    val hygieneTitle = composeTestRule.activity.getString(R.string.lexicon_theme_hygiene_title)
    composeTestRule.onNodeWithText(hygieneTitle).assertIsDisplayed()

    val startHygiene = composeTestRule.activity.getString(R.string.lexicon_start_theme, 6)
    composeTestRule.onNodeWithText(startHygiene).assertHeightIsAtLeast(48.dp)
  }

  @Test
  fun lexiconSession_supportsErrorlessRetryAndCompletesAllRoundsOnTablet() {
    val hygiene = BuiltInLexiconCatalog.getTheme(LexiconThemeId.HYGIENE)!!
    var sessionState by mutableStateOf(LexiconSessionEngine.createSession(hygiene, Random(42)))

    composeTestRule.setContent {
      AppTheme(layoutType = ScreenLayoutType.EXPANDED) {
        Box(modifier = Modifier.size(width = 1280.dp, height = 800.dp)) {
          LexiconSessionScreen(
            sessionState = sessionState,
            speechPrompter = NoOpSpeechPrompter,
            onSelectOption = { wordId ->
              sessionState = LexiconSessionEngine.submitAnswer(sessionState, wordId).state
            },
            onNextRound = {
              sessionState = LexiconSessionEngine.advanceToNextRound(sessionState)
            },
            onRestartSession = {
              sessionState = LexiconSessionEngine.createSession(hygiene, Random(42))
            },
            onChangeTheme = {},
          )
        }
      }
    }

    composeTestRule
      .onNodeWithTag(LEXICON_LISTEN_BUTTON_TAG)
      .assertIsDisplayed()
      .assertHeightIsAtLeast(48.dp)

    // Round 1: tap a distractor first, verify gentle feedback and disabled card, then tap target.
    val firstRound = sessionState.currentRound!!
    val firstDistractor = firstRound.options.first { it.wordId != firstRound.prompt.targetWordId }.wordId
    composeTestRule.onNodeWithTag("$LEXICON_OPTION_TAG_PREFIX${firstDistractor.name}").performClick()

    val retryText = composeTestRule.activity.getString(R.string.lexicon_feedback_retry)
    composeTestRule.onNodeWithText(retryText).assertIsDisplayed()
    composeTestRule
      .onNodeWithTag("$LEXICON_OPTION_TAG_PREFIX${firstDistractor.name}")
      .assertIsNotEnabled()

    // Complete all 6 rounds.
    repeat(sessionState.rounds.size) {
      val target = sessionState.currentRound!!.prompt.targetWordId
      composeTestRule
        .onNodeWithTag("$LEXICON_OPTION_TAG_PREFIX${target.name}")
        .assertHeightIsAtLeast(48.dp)
        .performClick()
      composeTestRule
        .onNodeWithTag(LEXICON_NEXT_BUTTON_TAG)
        .assertIsDisplayed()
        .assertHeightIsAtLeast(48.dp)
        .performClick()
    }

    composeTestRule.onNodeWithTag(LEXICON_SUMMARY_TAG).assertIsDisplayed()
    composeTestRule.onNodeWithTag(CARRYOVER_CARD_TAG).performScrollTo().assertIsDisplayed()
    composeTestRule
      .onNodeWithTag(CARRYOVER_SKIP_BUTTON_TAG)
      .performScrollTo()
      .assertHeightIsAtLeast(48.dp)
      .performClick()
    composeTestRule.onNodeWithTag(CARRYOVER_CARD_TAG).assertDoesNotExist()
  }

  @Test
  fun lexiconSession_showsWrittenFallbackWhenTtsUnavailableOnAudioStep() {
    val animals = BuiltInLexiconCatalog.getTheme(LexiconThemeId.ANIMALS)!!
    var sessionState = LexiconSessionEngine.createSession(animals, Random(15))
    // Advance to round index 3 (SELECT_PICTURE_FROM_AUDIO).
    repeat(3) {
      val target = sessionState.currentRound!!.prompt.targetWordId
      sessionState = LexiconSessionEngine.submitAnswer(sessionState, target).state
      sessionState = LexiconSessionEngine.advanceToNextRound(sessionState)
    }

    val unavailablePrompter =
      object : SpeechPrompter {
        override val isAvailable: Boolean = false

        override fun speak(text: String) = Unit
      }

    composeTestRule.setContent {
      AppTheme(layoutType = ScreenLayoutType.COMPACT) {
        LexiconSessionScreen(
          sessionState = sessionState,
          speechPrompter = unavailablePrompter,
          onSelectOption = {},
          onNextRound = {},
          onRestartSession = {},
          onChangeTheme = {},
        )
      }
    }

    val fallbackHint = composeTestRule.activity.getString(R.string.lexicon_audio_fallback_hint)
    composeTestRule.onNodeWithText(fallbackHint).assertIsDisplayed()
  }
}
