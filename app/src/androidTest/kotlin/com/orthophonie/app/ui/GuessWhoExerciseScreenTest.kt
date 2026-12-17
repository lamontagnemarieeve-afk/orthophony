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
import androidx.compose.ui.unit.dp
import com.orthophonie.app.R
import com.orthophonie.app.data.guesswho.BuiltInGuessWhoCatalog
import com.orthophonie.app.domain.usecase.GuessWhoSessionEngine
import com.orthophonie.app.ui.audio.NoOpSpeechPrompter
import com.orthophonie.app.ui.screens.EXERCISES_OPEN_MORPHOSYNTAX_TAG
import com.orthophonie.app.ui.screens.ExercisesScreen
import com.orthophonie.app.ui.screens.guesswho.GUESS_WHO_LISTEN_BUTTON_TAG
import com.orthophonie.app.ui.screens.guesswho.GUESS_WHO_NEXT_BUTTON_TAG
import com.orthophonie.app.ui.screens.guesswho.GUESS_WHO_OPTION_TAG_PREFIX
import com.orthophonie.app.ui.screens.guesswho.GUESS_WHO_SUMMARY_TAG
import com.orthophonie.app.ui.screens.guesswho.GuessWhoSessionScreen
import com.orthophonie.app.ui.theme.AppTheme
import kotlin.random.Random
import org.junit.Rule
import org.junit.Test

class GuessWhoExerciseScreenTest {
  @get:Rule
  val composeTestRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun exercisesScreen_opensMorphosyntaxGuessWhoSessionOnCompactViewport() {
    composeTestRule.setContent {
      AppTheme(layoutType = ScreenLayoutType.COMPACT) {
        Box(modifier = Modifier.size(width = 412.dp, height = 915.dp)) {
          ExercisesScreen(
            speechPrompter = NoOpSpeechPrompter,
            random = Random(42),
          )
        }
      }
    }

    composeTestRule
      .onNodeWithTag(EXERCISES_OPEN_MORPHOSYNTAX_TAG)
      .assertIsDisplayed()
      .assertHeightIsAtLeast(48.dp)
      .performClick()

    composeTestRule
      .onNodeWithTag(GUESS_WHO_LISTEN_BUTTON_TAG)
      .assertIsDisplayed()
      .assertHeightIsAtLeast(48.dp)
  }

  @Test
  fun guessWhoSession_supportsErrorlessEliminationAndCompletesAllRoundsOnTablet() {
    val characters = BuiltInGuessWhoCatalog.getCharacters()
    var sessionState by mutableStateOf(GuessWhoSessionEngine.createSession(characters, Random(42)))

    composeTestRule.setContent {
      AppTheme(layoutType = ScreenLayoutType.EXPANDED) {
        Box(modifier = Modifier.size(width = 1280.dp, height = 800.dp)) {
          GuessWhoSessionScreen(
            sessionState = sessionState,
            speechPrompter = NoOpSpeechPrompter,
            onSelectCharacter = { selectedId ->
              sessionState = GuessWhoSessionEngine.submitAnswer(sessionState, selectedId).state
            },
            onNextRound = {
              sessionState = GuessWhoSessionEngine.advanceToNextRound(sessionState)
            },
            onRestartSession = {
              sessionState = GuessWhoSessionEngine.createSession(characters, Random(42))
            },
            onNavigateBack = {},
          )
        }
      }
    }

    val firstRound = sessionState.currentRound!!
    val firstDistractor = firstRound.options.first { it.id != firstRound.prompt.targetCharacter.id }.id
    composeTestRule.onNodeWithTag("$GUESS_WHO_OPTION_TAG_PREFIX${firstDistractor.name}").performClick()

    val retryText = composeTestRule.activity.getString(R.string.guess_who_feedback_retry)
    composeTestRule.onNodeWithText(retryText).assertIsDisplayed()
    composeTestRule
      .onNodeWithTag("$GUESS_WHO_OPTION_TAG_PREFIX${firstDistractor.name}")
      .assertIsNotEnabled()

    repeat(sessionState.rounds.size) {
      val targetId = sessionState.currentRound!!.prompt.targetCharacter.id
      composeTestRule
        .onNodeWithTag("$GUESS_WHO_OPTION_TAG_PREFIX${targetId.name}")
        .assertHeightIsAtLeast(48.dp)
        .performClick()
      composeTestRule
        .onNodeWithTag(GUESS_WHO_NEXT_BUTTON_TAG)
        .assertIsDisplayed()
        .assertHeightIsAtLeast(48.dp)
        .performClick()
    }

    composeTestRule.onNodeWithTag(GUESS_WHO_SUMMARY_TAG).assertIsDisplayed()
  }
}
