package com.orthophonie.app.ui

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.orthophonie.app.AppContainer
import com.orthophonie.app.OrthophonAppRoot
import com.orthophonie.app.R
import com.orthophonie.app.ui.audio.NoOpSpeechPrompter
import com.orthophonie.app.ui.audio.NoOpSpeechRecognizerClient
import com.orthophonie.app.ui.navigation.NAV_BAR_TEST_TAG
import com.orthophonie.app.ui.navigation.NAV_DRAWER_TEST_TAG
import com.orthophonie.app.ui.navigation.NAV_RAIL_TEST_TAG
import com.orthophonie.app.ui.screens.ExercisesViewModel
import com.orthophonie.app.ui.theme.AppTheme
import org.junit.Rule
import org.junit.Test
import kotlin.random.Random

class AppNavigationShellTest {
  @get:Rule
  val composeTestRule = createAndroidComposeRule<ComponentActivity>()

  private val exercisesViewModel = ExercisesViewModel()

  private val testAppContainer =
    AppContainer(
      speechPrompterFactory = { NoOpSpeechPrompter },
      speechRecognizerFactory = { _, _ -> NoOpSpeechRecognizerClient },
      random = Random(42),
    )

  private fun setContentAtSize(
    width: Dp,
    height: Dp,
  ) {
    composeTestRule.setContent {
      AppTheme {
        Box(modifier = Modifier.size(width = width, height = height)) {
          OrthophonAppRoot(appContainer = testAppContainer, exercisesViewModel = exercisesViewModel)
        }
      }
    }
  }

  @Test
  fun compactViewport_rendersBottomBarAndNavigatesBetweenDestinations() {
    setContentAtSize(width = 412.dp, height = 915.dp)

    composeTestRule.onNodeWithTag(NAV_BAR_TEST_TAG).assertIsDisplayed()
    composeTestRule.onNodeWithTag(NAV_RAIL_TEST_TAG).assertDoesNotExist()
    composeTestRule.onNodeWithTag(NAV_DRAWER_TEST_TAG).assertDoesNotExist()

    val ctaText = composeTestRule.activity.getString(R.string.home_cta_exercises)
    composeTestRule.onNodeWithText(ctaText).assertIsDisplayed().assertHeightIsAtLeast(48.dp)

    // Tapping Home CTA navigates to Exercises.
    composeTestRule.onNodeWithText(ctaText).performClick()
    val exercisesHeading = composeTestRule.activity.getString(R.string.exercises_section_title)
    composeTestRule.onNodeWithText(exercisesHeading).assertIsDisplayed()

    // Tapping Profile tab navigates to Profile.
    val profileCd = composeTestRule.activity.getString(R.string.nav_profile_cd)
    composeTestRule.onNodeWithContentDescription(profileCd).performClick()
    val profileHeading = composeTestRule.activity.getString(R.string.profile_section_title)
    composeTestRule.onNodeWithText(profileHeading).assertIsDisplayed()

    // Tapping Settings tab navigates to Settings.
    val settingsCd = composeTestRule.activity.getString(R.string.nav_settings_cd)
    composeTestRule.onNodeWithContentDescription(settingsCd).performClick()
    val privacyTitle = composeTestRule.activity.getString(R.string.settings_privacy_title)
    composeTestRule.onNodeWithText(privacyTitle).assertIsDisplayed()
  }

  @Test
  fun mediumViewport_rendersNavigationRail() {
    setContentAtSize(width = 700.dp, height = 900.dp)

    composeTestRule.onNodeWithTag(NAV_RAIL_TEST_TAG).assertIsDisplayed()
    composeTestRule.onNodeWithTag(NAV_BAR_TEST_TAG).assertDoesNotExist()
    composeTestRule.onNodeWithTag(NAV_DRAWER_TEST_TAG).assertDoesNotExist()
  }

  @Test
  fun expandedViewport_rendersPermanentDrawer() {
    setContentAtSize(width = 1280.dp, height = 800.dp)

    composeTestRule.onNodeWithTag(NAV_DRAWER_TEST_TAG).assertIsDisplayed()
    composeTestRule.onNodeWithTag(NAV_BAR_TEST_TAG).assertDoesNotExist()
    composeTestRule.onNodeWithTag(NAV_RAIL_TEST_TAG).assertDoesNotExist()
  }
}
