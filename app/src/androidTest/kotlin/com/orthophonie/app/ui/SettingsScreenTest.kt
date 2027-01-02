package com.orthophonie.app.ui

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.orthophonie.app.AppContainer
import com.orthophonie.app.OrthophonAppRoot
import com.orthophonie.app.R
import com.orthophonie.app.domain.repository.InMemorySessionSettingsRepository
import com.orthophonie.app.domain.usecase.AVAILABLE_ROUND_COUNTS
import com.orthophonie.app.domain.usecase.DEFAULT_ROUND_COUNT
import com.orthophonie.app.ui.audio.NoOpSpeechPrompter
import com.orthophonie.app.ui.audio.NoOpSpeechRecognizerClient
import com.orthophonie.app.ui.components.SESSION_LENGTH_CHIP_TAG_PREFIX
import com.orthophonie.app.ui.components.SESSION_LENGTH_SELECTOR_TAG
import com.orthophonie.app.ui.screens.EXERCISES_OPEN_LEXICON_TAG
import com.orthophonie.app.ui.screens.ExercisesViewModel
import com.orthophonie.app.ui.screens.SettingsScreen
import com.orthophonie.app.ui.theme.AppTheme
import org.junit.Rule
import org.junit.Test
import kotlin.random.Random

class SettingsScreenTest {
  @get:Rule
  val composeTestRule = createAndroidComposeRule<ComponentActivity>()

  private val exercisesViewModel = ExercisesViewModel()

  @Test
  fun settingsScreen_rendersSessionLengthChipsAndUpdatesSelectionOnCompactViewport() {
    var selected by mutableIntStateOf(DEFAULT_ROUND_COUNT)
    composeTestRule.setContent {
      AppTheme(layoutType = ScreenLayoutType.COMPACT) {
        Box(modifier = Modifier.size(width = 412.dp, height = 915.dp)) {
          SettingsScreen(
            selectedRoundCount = selected,
            onSelectRoundCount = { selected = it },
          )
        }
      }
    }

    composeTestRule.onNodeWithTag(SESSION_LENGTH_SELECTOR_TAG).assertIsDisplayed()
    AVAILABLE_ROUND_COUNTS.forEach { count ->
      composeTestRule
        .onNodeWithTag("$SESSION_LENGTH_CHIP_TAG_PREFIX$count")
        .assertIsDisplayed()
        .assertHeightIsAtLeast(48.dp)
        .performClick()
        .assertIsSelected()
    }
  }

  @Test
  fun appRoot_roundCountSelectedInSettingsAppliesToExercisesWithoutPickerSelector() {
    val container =
      AppContainer(
        sessionSettingsRepository = InMemorySessionSettingsRepository(),
        speechPrompterFactory = { NoOpSpeechPrompter },
        speechRecognizerFactory = { _, _ -> NoOpSpeechRecognizerClient },
        random = Random(42),
      )

    composeTestRule.setContent {
      AppTheme {
        Box(modifier = Modifier.size(width = 412.dp, height = 915.dp)) {
          OrthophonAppRoot(appContainer = container, exercisesViewModel = exercisesViewModel)
        }
      }
    }

    val settingsCd = composeTestRule.activity.getString(R.string.nav_settings_cd)
    val exercisesCd = composeTestRule.activity.getString(R.string.nav_exercises_cd)

    composeTestRule.onNodeWithContentDescription(settingsCd).performClick()
    composeTestRule
      .onNodeWithTag("${SESSION_LENGTH_CHIP_TAG_PREFIX}3")
      .assertIsDisplayed()
      .assertHeightIsAtLeast(48.dp)
      .performClick()
      .assertIsSelected()

    composeTestRule.onNodeWithContentDescription(exercisesCd).performClick()
    composeTestRule.onNodeWithTag(EXERCISES_OPEN_LEXICON_TAG).performClick()
    composeTestRule.onNodeWithTag(SESSION_LENGTH_SELECTOR_TAG).assertDoesNotExist()

    val startLabel = composeTestRule.activity.getString(R.string.lexicon_start_theme, 2)
    composeTestRule
      .onAllNodesWithText(startLabel)
      .onFirst()
      .assertIsDisplayed()
      .performClick()

    val expectedProgress = composeTestRule.activity.getString(R.string.lexicon_progress, 1, 3)
    composeTestRule.onNodeWithText(expectedProgress).assertIsDisplayed()
  }
}
