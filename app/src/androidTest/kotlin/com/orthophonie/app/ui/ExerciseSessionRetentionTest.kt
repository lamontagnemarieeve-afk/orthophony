package com.orthophonie.app.ui

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.DeviceConfigurationOverride
import androidx.compose.ui.test.ForcedSize
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.ComposeTestRule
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
import com.orthophonie.app.domain.model.GuessWhoCharacter
import com.orthophonie.app.domain.model.GuessWhoRound
import com.orthophonie.app.domain.model.GuessWhoSessionState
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
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeSameInstanceAs
import org.junit.Rule
import org.junit.Test

// Names use underscores: DEX does not allow spaces in method names below API 30 (minSdk is 24).
class ExerciseSessionRetentionTest {
  @get:Rule
  val composeTestRule: ComposeTestRule = createEmptyComposeRule()

  @Test
  fun givenAnEliminatedChoice_whenTheActivityIsRecreated_thenTheSameSessionIsStillShown() {
    ActivityScenario.launch(MainActivity::class.java).use { appScenario: ActivityScenario<MainActivity> ->
      // Arrange
      val exercisesViewModel: ExercisesViewModel = exercisesViewModelOf(appScenario)
      val eliminatedChoiceTag: String = givenAnEliminatedChoiceInAReceptiveRound(exercisesViewModel)
      val sessionBeforeRecreation: GuessWhoSessionState? = exercisesViewModel.uiState.receptiveSession

      // Act
      appScenario.recreate()

      // Assert
      composeTestRule.onNodeWithTag(eliminatedChoiceTag).performScrollTo().assertIsNotEnabled()
      exercisesViewModelOf(appScenario).uiState.receptiveSession shouldBeSameInstanceAs sessionBeforeRecreation
    }
  }

  @Test
  fun givenAnEliminatedChoice_whenTheWindowWidens_thenTheChoiceStaysEliminated() {
    ActivityScenario.launch(ComponentActivity::class.java).use { appScenario: ActivityScenario<ComponentActivity> ->
      // Arrange
      val exercisesViewModel: ExercisesViewModel = ExercisesViewModel()
      val windowSize: MutableState<DpSize> = mutableStateOf(DpSize(412.dp, 915.dp))
      givenTheAppInAResizableWindow(appScenario, windowSize, exercisesViewModel)
      val eliminatedChoiceTag: String = givenAnEliminatedChoiceInAReceptiveRound(exercisesViewModel)

      listOf(
        DpSize(700.dp, 900.dp) to NAV_RAIL_TEST_TAG,
        DpSize(1280.dp, 800.dp) to NAV_DRAWER_TEST_TAG,
      ).forEach { (widerSize: DpSize, navigationTag: String) ->
        // Act
        composeTestRule.runOnIdle { windowSize.value = widerSize }

        // Assert
        composeTestRule.onNodeWithTag(navigationTag).assertIsDisplayed()
        composeTestRule.onNodeWithTag(eliminatedChoiceTag).performScrollTo().assertIsNotEnabled()
      }
    }
  }

  @Test
  fun givenASessionInProgress_whenLeavingTheTabAndReturning_thenTheSessionIsDiscarded() {
    ActivityScenario.launch(MainActivity::class.java).use { appScenario: ActivityScenario<MainActivity> ->
      // Arrange
      val exercisesViewModel: ExercisesViewModel = exercisesViewModelOf(appScenario)
      givenAnEliminatedChoiceInAReceptiveRound(exercisesViewModel)

      // Act
      openTab(R.string.nav_profile_cd)
      openTab(R.string.nav_exercises_cd)

      // Assert
      composeTestRule.onNodeWithTag(EXERCISES_OPEN_MORPHOSYNTAX_TAG).assertExists()
      composeTestRule.runOnIdle { exercisesViewModel.uiState shouldBe ExercisesUiState() }
    }
  }

  @Test
  fun givenASessionInProgress_whenTheTabIsReenteredBeforeTheCrossfadeEnds_thenTheSessionIsDiscarded() {
    ActivityScenario.launch(MainActivity::class.java).use { appScenario: ActivityScenario<MainActivity> ->
      // Arrange
      val exercisesViewModel: ExercisesViewModel = exercisesViewModelOf(appScenario)
      givenAReceptiveSession()

      // Act
      composeTestRule.mainClock.autoAdvance = false
      openTab(R.string.nav_profile_cd)
      composeTestRule.mainClock.advanceTimeBy(100)
      openTab(R.string.nav_exercises_cd)
      composeTestRule.mainClock.autoAdvance = true

      // Assert
      composeTestRule.runOnIdle { exercisesViewModel.uiState shouldBe ExercisesUiState() }
    }
  }

  private fun exercisesViewModelOf(appScenario: ActivityScenario<MainActivity>): ExercisesViewModel {
    lateinit var exercisesViewModel: ExercisesViewModel
    appScenario.onActivity { exercisesViewModel = ViewModelProvider(it)[ExercisesViewModel::class.java] }
    return exercisesViewModel
  }

  private fun givenTheAppInAResizableWindow(
    appScenario: ActivityScenario<ComponentActivity>,
    windowSize: MutableState<DpSize>,
    exercisesViewModel: ExercisesViewModel,
  ) {
    val silentAppContainer: AppContainer =
      AppContainer(
        speechPrompterFactory = { NoOpSpeechPrompter },
        speechRecognizerFactory = { _, _ -> NoOpSpeechRecognizerClient },
      )
    appScenario.onActivity { activity: ComponentActivity ->
      activity.setContent {
        DeviceConfigurationOverride(DeviceConfigurationOverride.ForcedSize(windowSize.value)) {
          AppTheme { OrthophonAppRoot(appContainer = silentAppContainer, exercisesViewModel = exercisesViewModel) }
        }
      }
    }
  }

  private fun givenAReceptiveSession() {
    openTab(R.string.nav_exercises_cd)
    composeTestRule.onNodeWithTag(EXERCISES_OPEN_MORPHOSYNTAX_TAG).performScrollTo().performClick()
    composeTestRule.onNodeWithTag(GUESS_WHO_MODE_RECEPTIVE_TAG).performScrollTo().performClick()
  }

  /** Picks a distractor, which stays disabled for the rest of the round; returns its tag. */
  private fun givenAnEliminatedChoiceInAReceptiveRound(exercisesViewModel: ExercisesViewModel): String {
    givenAReceptiveSession()
    val currentRound: GuessWhoRound =
      composeTestRule.runOnIdle { exercisesViewModel.uiState.receptiveSession!!.currentRound!! }
    val distractor: GuessWhoCharacter = currentRound.options.first { it.id != currentRound.prompt.targetCharacter.id }
    val distractorTag: String = "$GUESS_WHO_OPTION_TAG_PREFIX${distractor.id.name}"
    composeTestRule.onNodeWithTag(distractorTag).performScrollTo().performClick()
    composeTestRule.onNodeWithTag(distractorTag).assertIsNotEnabled()
    return distractorTag
  }

  private fun openTab(contentDescriptionRes: Int) {
    val tabDescription: String =
      InstrumentationRegistry.getInstrumentation().targetContext.getString(contentDescriptionRes)
    composeTestRule.onNodeWithContentDescription(tabDescription).performClick()
  }
}
