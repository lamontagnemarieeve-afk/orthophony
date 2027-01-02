package com.orthophonie.app.ui

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.DeviceConfigurationOverride
import androidx.compose.ui.test.ForcedSize
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import com.orthophonie.app.AppContainer
import com.orthophonie.app.MainActivity
import com.orthophonie.app.OrthophonAppRoot
import com.orthophonie.app.R
import com.orthophonie.app.ui.audio.NoOpSpeechPrompter
import com.orthophonie.app.ui.audio.NoOpSpeechRecognizerClient
import com.orthophonie.app.ui.navigation.NAV_DRAWER_TEST_TAG
import com.orthophonie.app.ui.navigation.NAV_RAIL_TEST_TAG
import com.orthophonie.app.ui.screens.EXERCISES_OPEN_MORPHOSYNTAX_TAG
import com.orthophonie.app.ui.screens.ExercisesUiState
import com.orthophonie.app.ui.screens.ExercisesViewModel
import com.orthophonie.app.ui.screens.guesswho.GUESS_WHO_MODE_RECEPTIVE_TAG
import com.orthophonie.app.ui.screens.guesswho.GUESS_WHO_OPTION_TAG_PREFIX
import com.orthophonie.app.ui.theme.AppTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Rule
import org.junit.Test

class ExerciseSessionRetentionTest {
  @get:Rule
  val composeTestRule = createEmptyComposeRule()

  @Test
  fun receptiveSession_survivesActivityRecreation() {
    ActivityScenario.launch(MainActivity::class.java).use { scenario ->
      lateinit var viewModel: ExercisesViewModel
      scenario.onActivity { viewModel = ViewModelProvider(it)[ExercisesViewModel::class.java] }
      openReceptiveSession()
      val eliminatedTag = answerWrongly(viewModel)
      val sessionBefore = viewModel.uiState.receptiveSession

      scenario.recreate()

      composeTestRule.onNodeWithTag(eliminatedTag).performScrollTo().assertIsNotEnabled()
      scenario.onActivity {
        assertSame(sessionBefore, ViewModelProvider(it)[ExercisesViewModel::class.java].uiState.receptiveSession)
      }
    }
  }

  @Test
  fun receptiveSession_survivesWidthChangesButNotLeavingTheTab() {
    val viewModel = ExercisesViewModel()
    val appContainer =
      AppContainer(
        speechPrompterFactory = { NoOpSpeechPrompter },
        speechRecognizerFactory = { _, _ -> NoOpSpeechRecognizerClient },
      )
    var windowSize by mutableStateOf(DpSize(412.dp, 915.dp))

    ActivityScenario.launch(ComponentActivity::class.java).use { scenario ->
      scenario.onActivity { activity ->
        activity.setContent {
          DeviceConfigurationOverride(DeviceConfigurationOverride.ForcedSize(windowSize)) {
            AppTheme { OrthophonAppRoot(appContainer = appContainer, exercisesViewModel = viewModel) }
          }
        }
      }
      openReceptiveSession()
      val eliminatedTag = answerWrongly(viewModel)

      listOf(
        DpSize(700.dp, 900.dp) to NAV_RAIL_TEST_TAG,
        DpSize(1280.dp, 800.dp) to NAV_DRAWER_TEST_TAG,
      ).forEach { (size, navigationTag) ->
        composeTestRule.runOnIdle { windowSize = size }
        composeTestRule.onNodeWithTag(navigationTag).assertIsDisplayed()
        composeTestRule.onNodeWithTag(eliminatedTag).performScrollTo().assertIsNotEnabled()
      }

      openTab(R.string.nav_profile_cd)
      openTab(R.string.nav_exercises_cd)

      composeTestRule.onNodeWithTag(EXERCISES_OPEN_MORPHOSYNTAX_TAG).assertExists()
      composeTestRule.runOnIdle { assertEquals(ExercisesUiState(), viewModel.uiState) }
    }
  }

  @Test
  fun receptiveSession_isDiscardedWhenTheTabIsReenteredBeforeTheCrossfadeEnds() {
    ActivityScenario.launch(MainActivity::class.java).use { scenario ->
      lateinit var viewModel: ExercisesViewModel
      scenario.onActivity { viewModel = ViewModelProvider(it)[ExercisesViewModel::class.java] }
      openReceptiveSession()

      composeTestRule.mainClock.autoAdvance = false
      openTab(R.string.nav_profile_cd)
      composeTestRule.mainClock.advanceTimeBy(100)
      openTab(R.string.nav_exercises_cd)
      composeTestRule.mainClock.autoAdvance = true

      composeTestRule.runOnIdle { assertEquals(ExercisesUiState(), viewModel.uiState) }
    }
  }

  private fun openTab(contentDescriptionRes: Int) {
    val description = InstrumentationRegistry.getInstrumentation().targetContext.getString(contentDescriptionRes)
    composeTestRule.onNodeWithContentDescription(description).performClick()
  }

  private fun openReceptiveSession() {
    openTab(R.string.nav_exercises_cd)
    composeTestRule.onNodeWithTag(EXERCISES_OPEN_MORPHOSYNTAX_TAG).performScrollTo().performClick()
    composeTestRule.onNodeWithTag(GUESS_WHO_MODE_RECEPTIVE_TAG).performScrollTo().performClick()
  }

  /** Picks a distractor, which stays disabled for the rest of the round; returns its tag. */
  private fun answerWrongly(viewModel: ExercisesViewModel): String {
    val round = composeTestRule.runOnIdle { viewModel.uiState.receptiveSession!!.currentRound!! }
    val distractor = round.options.first { it.id != round.prompt.targetCharacter.id }
    val tag = "$GUESS_WHO_OPTION_TAG_PREFIX${distractor.id.name}"
    composeTestRule.onNodeWithTag(tag).performScrollTo().performClick()
    composeTestRule.onNodeWithTag(tag).assertIsNotEnabled()
    return tag
  }
}
