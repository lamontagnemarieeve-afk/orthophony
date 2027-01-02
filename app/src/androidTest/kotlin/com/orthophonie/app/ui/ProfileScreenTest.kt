package com.orthophonie.app.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertContentDescriptionContains
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import com.orthophonie.app.R
import com.orthophonie.app.domain.model.EvaluationRecord
import com.orthophonie.app.domain.model.PillarId
import com.orthophonie.app.domain.model.computePillarEvaluations
import com.orthophonie.app.ui.components.PROFILE_RADAR_CANVAS_TAG
import com.orthophonie.app.ui.components.PROFILE_RADAR_CARD_TAG
import com.orthophonie.app.ui.screens.ProfileScreen
import com.orthophonie.app.ui.screens.pillarCardTag
import com.orthophonie.app.ui.theme.AppTheme
import org.junit.Rule
import org.junit.Test

class ProfileScreenTest {
  @get:Rule
  val composeTestRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun emptyState_displaysAllSixPillarsWithNeutralPlaceholders() {
    val evaluations = computePillarEvaluations(emptyList())
    composeTestRule.setContent {
      AppTheme(layoutType = ScreenLayoutType.COMPACT) {
        ProfileScreen(evaluations = evaluations)
      }
    }

    val activity = composeTestRule.activity
    composeTestRule.onNodeWithText(activity.getString(R.string.profile_section_title)).assertIsDisplayed()
    composeTestRule.onNodeWithTag(PROFILE_RADAR_CARD_TAG).performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag(PROFILE_RADAR_CANVAS_TAG).assertIsDisplayed()
    composeTestRule.onNodeWithText(activity.getString(R.string.profile_radar_empty_hint)).assertIsDisplayed()
    PillarId.entries.forEach { pillarId ->
      composeTestRule.onNodeWithTag(pillarCardTag(pillarId)).performScrollTo().assertIsDisplayed()
    }
  }

  @Test
  fun memoryPillar_isShownAsAvailable() {
    composeTestRule.setContent {
      AppTheme(layoutType = ScreenLayoutType.COMPACT) {
        ProfileScreen(evaluations = computePillarEvaluations(emptyList()))
      }
    }

    val tag = pillarCardTag(PillarId.VERBAL_WORKING_MEMORY)
    composeTestRule.onNodeWithTag(tag).performScrollTo()
    composeTestRule
      .onNode(hasTestTag(tag) and hasText(composeTestRule.activity.getString(R.string.profile_badge_available)))
      .assertIsDisplayed()
  }

  @Test
  fun populatedState_displaysPercentagesAndAllTimeTotalWhenAboveWindow() {
    val records =
      buildList {
        repeat(60) { index ->
          add(EvaluationRecord(PillarId.LEXICON, firstTrySuccess = index >= 20, timestampMs = index.toLong()))
        }
      }
    val evaluations = computePillarEvaluations(records)

    composeTestRule.setContent {
      AppTheme(layoutType = ScreenLayoutType.EXPANDED) {
        ProfileScreen(evaluations = evaluations)
      }
    }

    val activity = composeTestRule.activity
    composeTestRule.onNodeWithTag(PROFILE_RADAR_CARD_TAG).assertIsDisplayed()
    composeTestRule
      .onNodeWithTag(PROFILE_RADAR_CANVAS_TAG)
      .assertContentDescriptionContains(activity.getString(R.string.pillar_lexicon_title), substring = true)
    composeTestRule.onNodeWithTag(pillarCardTag(PillarId.LEXICON)).performScrollTo()
    composeTestRule
      .onNode(
        hasTestTag(pillarCardTag(PillarId.LEXICON)) and
          hasText(activity.getString(R.string.profile_percent_value, 80), substring = true),
      ).assertIsDisplayed()
    composeTestRule
      .onNodeWithText(activity.resources.getQuantityString(R.plurals.profile_all_time_total, 60, 60))
      .assertIsDisplayed()
  }
}
