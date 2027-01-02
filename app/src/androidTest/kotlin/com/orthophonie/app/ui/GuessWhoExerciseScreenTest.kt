package com.orthophonie.app.ui

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onChildren
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import com.orthophonie.app.R
import com.orthophonie.app.data.guesswho.BuiltInGuessWhoCatalog
import com.orthophonie.app.data.lexicon.BuiltInLexiconCatalog
import com.orthophonie.app.domain.model.CharacterGender
import com.orthophonie.app.domain.model.DescriptionTileId
import com.orthophonie.app.domain.model.HairColor
import com.orthophonie.app.domain.morphosyntax.FrenchMorphosyntaxPack
import com.orthophonie.app.domain.usecase.AVAILABLE_ROUND_COUNTS
import com.orthophonie.app.domain.usecase.GuessWhoDescribeEngine
import com.orthophonie.app.domain.usecase.GuessWhoSessionEngine
import com.orthophonie.app.domain.usecase.GuessWhoVoiceEngine
import com.orthophonie.app.ui.audio.NoOpSpeechPrompter
import com.orthophonie.app.ui.audio.NoOpSpeechRecognizerClient
import com.orthophonie.app.ui.audio.SpeechPrompter
import com.orthophonie.app.ui.components.CARRYOVER_CARD_TAG
import com.orthophonie.app.ui.components.CARRYOVER_SKIP_BUTTON_TAG
import com.orthophonie.app.ui.components.SESSION_LENGTH_SELECTOR_TAG
import com.orthophonie.app.ui.guesswho.GuessWhoResourceMapper
import com.orthophonie.app.ui.guesswho.cluePictograms
import com.orthophonie.app.ui.screens.EXERCISES_OPEN_MORPHOSYNTAX_TAG
import com.orthophonie.app.ui.screens.ExercisesScreen
import com.orthophonie.app.ui.screens.ExercisesViewModel
import com.orthophonie.app.ui.screens.guesswho.GUESS_WHO_CLUE_PICTOGRAMS_TAG
import com.orthophonie.app.ui.screens.guesswho.GUESS_WHO_DESCRIBE_CHECK_TAG
import com.orthophonie.app.ui.screens.guesswho.GUESS_WHO_DESCRIBE_FEEDBACK_REPLAY_TAG
import com.orthophonie.app.ui.screens.guesswho.GUESS_WHO_DESCRIBE_FEEDBACK_TAG
import com.orthophonie.app.ui.screens.guesswho.GUESS_WHO_DESCRIBE_NEXT_TAG
import com.orthophonie.app.ui.screens.guesswho.GUESS_WHO_DESCRIBE_PLACED_TAG_PREFIX
import com.orthophonie.app.ui.screens.guesswho.GUESS_WHO_DESCRIBE_STARTER_APPLY_TAG
import com.orthophonie.app.ui.screens.guesswho.GUESS_WHO_DESCRIBE_STARTER_CARD_TAG
import com.orthophonie.app.ui.screens.guesswho.GUESS_WHO_DESCRIBE_STARTER_TOGGLE_TAG
import com.orthophonie.app.ui.screens.guesswho.GUESS_WHO_DESCRIBE_SUMMARY_TAG
import com.orthophonie.app.ui.screens.guesswho.GUESS_WHO_DESCRIBE_TILE_ICON_TAG_PREFIX
import com.orthophonie.app.ui.screens.guesswho.GUESS_WHO_DESCRIBE_TILE_TAG_PREFIX
import com.orthophonie.app.ui.screens.guesswho.GUESS_WHO_LISTEN_BUTTON_TAG
import com.orthophonie.app.ui.screens.guesswho.GUESS_WHO_MODE_DESCRIBE_TAG
import com.orthophonie.app.ui.screens.guesswho.GUESS_WHO_MODE_RECEPTIVE_TAG
import com.orthophonie.app.ui.screens.guesswho.GUESS_WHO_MODE_VOICE_TAG
import com.orthophonie.app.ui.screens.guesswho.GUESS_WHO_NEXT_BUTTON_TAG
import com.orthophonie.app.ui.screens.guesswho.GUESS_WHO_OPTION_TAG_PREFIX
import com.orthophonie.app.ui.screens.guesswho.GUESS_WHO_SUMMARY_TAG
import com.orthophonie.app.ui.screens.guesswho.GUESS_WHO_VOICE_DEBUG_TAG
import com.orthophonie.app.ui.screens.guesswho.GUESS_WHO_VOICE_FEEDBACK_TAG
import com.orthophonie.app.ui.screens.guesswho.GUESS_WHO_VOICE_HEARD_TAG
import com.orthophonie.app.ui.screens.guesswho.GUESS_WHO_VOICE_MIC_TAG
import com.orthophonie.app.ui.screens.guesswho.GUESS_WHO_VOICE_NEXT_TAG
import com.orthophonie.app.ui.screens.guesswho.GUESS_WHO_VOICE_SUMMARY_TAG
import com.orthophonie.app.ui.screens.guesswho.GuessWhoDescribeSessionScreen
import com.orthophonie.app.ui.screens.guesswho.GuessWhoSessionScreen
import com.orthophonie.app.ui.screens.guesswho.GuessWhoVoiceSessionScreen
import com.orthophonie.app.ui.theme.AppTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import kotlin.random.Random

class GuessWhoExerciseScreenTest {
  @get:Rule
  val composeTestRule = createAndroidComposeRule<ComponentActivity>()

  private val exercisesViewModel = ExercisesViewModel()

  @Test
  fun exercisesScreen_opensMorphosyntaxModePickerAndReceptiveSessionOnCompactViewport() {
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
      .onNodeWithTag(GUESS_WHO_MODE_DESCRIBE_TAG)
      .assertIsDisplayed()
      .assertHeightIsAtLeast(48.dp)

    composeTestRule
      .onNodeWithTag(GUESS_WHO_MODE_VOICE_TAG)
      .assertIsDisplayed()
      .assertHeightIsAtLeast(48.dp)

    composeTestRule
      .onNodeWithTag(GUESS_WHO_MODE_RECEPTIVE_TAG)
      .assertIsDisplayed()
      .assertHeightIsAtLeast(48.dp)
      .performClick()

    composeTestRule
      .onNodeWithTag(GUESS_WHO_CLUE_PICTOGRAMS_TAG)
      .assertIsDisplayed()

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
    composeTestRule
      .onNodeWithTag(GUESS_WHO_CLUE_PICTOGRAMS_TAG)
      .assertIsDisplayed()
    composeTestRule
      .onNodeWithTag(GUESS_WHO_CLUE_PICTOGRAMS_TAG, useUnmergedTree = true)
      .onChildren()
      .assertCountEquals(GuessWhoResourceMapper.cluePictograms(firstRound.prompt.clue).size)

    val firstDistractor = firstRound.options.first { it.id != firstRound.prompt.targetCharacter.id }.id
    composeTestRule.onNodeWithTag("$GUESS_WHO_OPTION_TAG_PREFIX${firstDistractor.name}").performClick()

    val retryText = composeTestRule.activity.getString(R.string.guess_who_feedback_retry)
    composeTestRule.onNodeWithText(retryText).assertIsDisplayed()
    composeTestRule
      .onNodeWithTag("$GUESS_WHO_OPTION_TAG_PREFIX${firstDistractor.name}")
      .assertIsNotEnabled()

    repeat(sessionState.rounds.size) {
      val targetId =
        sessionState.currentRound!!
          .prompt.targetCharacter.id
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
    composeTestRule.onNodeWithTag(CARRYOVER_CARD_TAG).performScrollTo().assertIsDisplayed()
    composeTestRule
      .onNodeWithTag(CARRYOVER_SKIP_BUTTON_TAG)
      .performScrollTo()
      .assertHeightIsAtLeast(48.dp)
      .performClick()
    composeTestRule.onNodeWithTag(CARRYOVER_CARD_TAG).assertDoesNotExist()
  }

  @Test
  fun guessWhoDescribeSession_validatesTileSequenceAndCompletesRoundOnTablet() {
    val characters = BuiltInGuessWhoCatalog.getCharacters()
    var sessionState by mutableStateOf(GuessWhoDescribeEngine.createSession(characters, Random(42)))

    composeTestRule.setContent {
      AppTheme(layoutType = ScreenLayoutType.EXPANDED) {
        Box(modifier = Modifier.size(width = 1280.dp, height = 800.dp)) {
          GuessWhoDescribeSessionScreen(
            sessionState = sessionState,
            speechPrompter = NoOpSpeechPrompter,
            onAppendTile = { tileId ->
              sessionState = GuessWhoDescribeEngine.appendTile(sessionState, tileId)
            },
            onRemoveTileAt = { index ->
              sessionState = GuessWhoDescribeEngine.removeTileAt(sessionState, index)
            },
            onClearTiles = {
              sessionState = GuessWhoDescribeEngine.clearTiles(sessionState)
            },
            onCheckDescription = {
              sessionState = GuessWhoDescribeEngine.submitDescription(sessionState).state
            },
            onNextRound = {
              sessionState = GuessWhoDescribeEngine.advanceToNextRound(sessionState)
            },
            onRestartSession = {
              sessionState = GuessWhoDescribeEngine.createSession(characters, Random(42))
            },
            onNavigateBack = {},
          )
        }
      }
    }

    // Leading pictograms render inside WordTileChip in both tile bank and placed tiles.
    composeTestRule
      .onNodeWithTag(
        "$GUESS_WHO_DESCRIBE_TILE_ICON_TAG_PREFIX${DescriptionTileId.TRAIT_BLOND_HAIR.name}",
        useUnmergedTree = true,
      ).assertIsDisplayed()
    composeTestRule
      .onNodeWithTag("$GUESS_WHO_DESCRIBE_TILE_TAG_PREFIX${DescriptionTileId.SUBJECT_HE.name}")
      .assertHeightIsAtLeast(48.dp)
      .performClick()
    composeTestRule
      .onAllNodesWithTag(
        "$GUESS_WHO_DESCRIBE_TILE_ICON_TAG_PREFIX${DescriptionTileId.SUBJECT_HE.name}",
        useUnmergedTree = true,
      ).assertCountEquals(2)
    composeTestRule
      .onNodeWithTag(GUESS_WHO_DESCRIBE_CHECK_TAG)
      .assertHeightIsAtLeast(48.dp)
      .performClick()
    composeTestRule.onNodeWithTag(GUESS_WHO_DESCRIBE_FEEDBACK_TAG).assertIsDisplayed()

    // Clear and complete all rounds with unique tile descriptions.
    repeat(sessionState.rounds.size) {
      val current = sessionState.currentRound!!
      sessionState = GuessWhoDescribeEngine.clearTiles(sessionState)
      val target = current.targetCharacter
      val subject =
        if (target.gender == CharacterGender.MASCULINE) {
          DescriptionTileId.SUBJECT_HE
        } else {
          DescriptionTileId.SUBJECT_SHE
        }
      val hair =
        if (target.hairColor == HairColor.BLOND) {
          DescriptionTileId.TRAIT_BLOND_HAIR
        } else {
          DescriptionTileId.TRAIT_BROWN_HAIR
        }
      val tiles =
        buildList {
          add(subject)
          add(DescriptionTileId.VERB_HAS)
          add(hair)
          if (target.hasGlasses) {
            add(DescriptionTileId.CONNECTOR_AND)
            add(DescriptionTileId.TRAIT_GLASSES)
          } else {
            add(DescriptionTileId.TRAIT_NO_GLASSES)
          }
          if (target.hasHat) {
            add(DescriptionTileId.CONNECTOR_AND)
            add(DescriptionTileId.TRAIT_HAT)
          } else {
            add(DescriptionTileId.TRAIT_NO_HAT)
          }
        }
      tiles.forEach { tileId ->
        sessionState = GuessWhoDescribeEngine.appendTile(sessionState, tileId)
      }
      sessionState = GuessWhoDescribeEngine.submitDescription(sessionState).state
      composeTestRule
        .onNodeWithTag(GUESS_WHO_DESCRIBE_NEXT_TAG)
        .assertIsDisplayed()
        .assertHeightIsAtLeast(48.dp)
        .performClick()
    }

    composeTestRule.onNodeWithTag(GUESS_WHO_DESCRIBE_SUMMARY_TAG).assertIsDisplayed()
    composeTestRule.onNodeWithTag(CARRYOVER_CARD_TAG).performScrollTo().assertIsDisplayed()
    composeTestRule
      .onNodeWithTag(CARRYOVER_SKIP_BUTTON_TAG)
      .performScrollTo()
      .assertHeightIsAtLeast(48.dp)
      .performClick()
    composeTestRule.onNodeWithTag(CARRYOVER_CARD_TAG).assertDoesNotExist()
  }

  @Test
  fun guessWhoVoiceSession_showsDebugCardTranscriptAndAllowsAdvancingOnTablet() {
    val characters = BuiltInGuessWhoCatalog.getCharacters()
    var sessionState by mutableStateOf(GuessWhoVoiceEngine.createSession(characters, Random(42)))

    composeTestRule.setContent {
      AppTheme(layoutType = ScreenLayoutType.EXPANDED) {
        Box(modifier = Modifier.size(width = 1280.dp, height = 800.dp)) {
          GuessWhoVoiceSessionScreen(
            sessionState = sessionState,
            speechPrompter = NoOpSpeechPrompter,
            speechRecognizer = NoOpSpeechRecognizerClient,
            onSubmitTranscript = { text ->
              sessionState = GuessWhoVoiceEngine.submitTranscript(sessionState, text).state
            },
            onNextRound = {
              sessionState = GuessWhoVoiceEngine.advanceToNextRound(sessionState)
            },
            onRestartSession = {
              sessionState = GuessWhoVoiceEngine.createSession(characters, Random(42))
            },
            onNavigateBack = {},
          )
        }
      }
    }

    composeTestRule
      .onNodeWithTag(GUESS_WHO_VOICE_MIC_TAG)
      .assertIsDisplayed()
      .assertHeightIsAtLeast(48.dp)
    composeTestRule.onNodeWithTag(GUESS_WHO_VOICE_HEARD_TAG).assertIsDisplayed()
    composeTestRule.onNodeWithTag(GUESS_WHO_VOICE_DEBUG_TAG).assertIsDisplayed()

    // Simulate a recognized transcript and verify feedback renders.
    sessionState = GuessWhoVoiceEngine.submitTranscript(sessionState, "bonjour").state
    composeTestRule.onNodeWithTag(GUESS_WHO_VOICE_FEEDBACK_TAG).assertIsDisplayed()

    // Advance across all rounds to summary screen.
    repeat(sessionState.rounds.size) {
      composeTestRule
        .onNodeWithTag(GUESS_WHO_VOICE_NEXT_TAG)
        .assertIsDisplayed()
        .assertHeightIsAtLeast(48.dp)
        .performClick()
    }

    composeTestRule.onNodeWithTag(GUESS_WHO_VOICE_SUMMARY_TAG).assertIsDisplayed()
  }

  @Test
  fun guessWhoModePicker_usesConfiguredRoundCountAndHidesSelector() {
    var selectedRoundCount by mutableStateOf(AVAILABLE_ROUND_COUNTS.first())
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
            selectedRoundCount = selectedRoundCount,
            random = Random(42),
          )
        }
      }
    }

    composeTestRule
      .onNodeWithTag(EXERCISES_OPEN_MORPHOSYNTAX_TAG)
      .assertIsDisplayed()
      .performClick()

    composeTestRule.onNodeWithTag(SESSION_LENGTH_SELECTOR_TAG).assertDoesNotExist()

    val backToModes = composeTestRule.activity.getString(R.string.guess_who_back_to_modes)
    AVAILABLE_ROUND_COUNTS.forEach { count ->
      composeTestRule.runOnIdle { selectedRoundCount = count }

      composeTestRule
        .onNodeWithTag(GUESS_WHO_MODE_RECEPTIVE_TAG)
        .assertIsDisplayed()
        .performClick()

      val expectedProgress = composeTestRule.activity.getString(R.string.guess_who_progress, 1, count)
      composeTestRule.onNodeWithText(expectedProgress).assertIsDisplayed()

      composeTestRule
        .onNodeWithText(backToModes)
        .assertHeightIsAtLeast(48.dp)
        .performClick()
    }

    composeTestRule.runOnIdle { selectedRoundCount = 3 }
    composeTestRule
      .onNodeWithTag(GUESS_WHO_MODE_DESCRIBE_TAG)
      .assertIsDisplayed()
      .performClick()

    val expectedDescribeProgress = composeTestRule.activity.getString(R.string.guess_who_describe_progress, 1, 3)
    composeTestRule.onNodeWithText(expectedDescribeProgress).assertIsDisplayed()
  }

  @Test
  fun guessWhoDescribeSession_autoSpeaksAndReplaysErrorFeedbackAndAppliesStarterModel() {
    val characters = BuiltInGuessWhoCatalog.getCharacters()
    var sessionState by mutableStateOf(GuessWhoDescribeEngine.createSession(characters, Random(42)))
    val recorder = RecordingSpeechPrompter()

    composeTestRule.setContent {
      AppTheme(layoutType = ScreenLayoutType.COMPACT) {
        Box(modifier = Modifier.size(width = 412.dp, height = 915.dp)) {
          GuessWhoDescribeSessionScreen(
            sessionState = sessionState,
            speechPrompter = recorder,
            onAppendTile = { tileId ->
              sessionState = GuessWhoDescribeEngine.appendTile(sessionState, tileId)
            },
            onRemoveTileAt = { index ->
              sessionState = GuessWhoDescribeEngine.removeTileAt(sessionState, index)
            },
            onClearTiles = {
              sessionState = GuessWhoDescribeEngine.clearTiles(sessionState)
            },
            onShowStarterModel = {
              sessionState = GuessWhoDescribeEngine.showStarterModel(sessionState)
            },
            onApplyStarterModel = {
              sessionState = GuessWhoDescribeEngine.applyStarterModel(sessionState)
            },
            onCheckDescription = {
              sessionState = GuessWhoDescribeEngine.submitDescription(sessionState).state
            },
            onNextRound = {
              sessionState = GuessWhoDescribeEngine.advanceToNextRound(sessionState)
            },
            onRestartSession = {
              sessionState = GuessWhoDescribeEngine.createSession(characters, Random(42))
            },
            onNavigateBack = {},
          )
        }
      }
    }

    // Starter toggle reveals the preview card and « Utiliser ce début » populates starter tiles.
    val expectedStarter =
      FrenchMorphosyntaxPack.descriptionGrammar.starterModelFor(sessionState.currentRound!!.targetCharacter)
    composeTestRule
      .onNodeWithTag(GUESS_WHO_DESCRIBE_STARTER_TOGGLE_TAG)
      .performScrollTo()
      .assertIsDisplayed()
      .assertHeightIsAtLeast(48.dp)
      .performClick()

    composeTestRule
      .onNodeWithTag(GUESS_WHO_DESCRIBE_STARTER_CARD_TAG)
      .performScrollTo()
      .assertIsDisplayed()
    composeTestRule
      .onNodeWithTag(GUESS_WHO_DESCRIBE_STARTER_APPLY_TAG)
      .performScrollTo()
      .assertIsDisplayed()
      .assertHeightIsAtLeast(48.dp)
      .performClick()

    composeTestRule.runOnIdle {
      assertEquals(expectedStarter, sessionState.currentRound!!.selectedTiles)
    }
    expectedStarter.indices.forEach { index ->
      composeTestRule
        .onNodeWithTag("$GUESS_WHO_DESCRIBE_PLACED_TAG_PREFIX$index")
        .performScrollTo()
        .assertIsDisplayed()
    }

    // Submitting only the starter (missing trait) auto-speaks the error KP feedback.
    val expectedFeedback = composeTestRule.activity.getString(R.string.guess_who_describe_issue_missing_trait)
    recorder.spokenTexts.clear()
    composeTestRule
      .onNodeWithTag(GUESS_WHO_DESCRIBE_CHECK_TAG)
      .performScrollTo()
      .assertHeightIsAtLeast(48.dp)
      .performClick()

    composeTestRule.onNodeWithTag(GUESS_WHO_DESCRIBE_FEEDBACK_TAG).performScrollTo().assertIsDisplayed()
    composeTestRule.runOnIdle {
      assertTrue(expectedFeedback in recorder.spokenTexts)
    }

    // Tapping the replay button speaks the error KP feedback again.
    val countBeforeReplay = recorder.spokenTexts.count { it == expectedFeedback }
    composeTestRule
      .onNodeWithTag(GUESS_WHO_DESCRIBE_FEEDBACK_REPLAY_TAG)
      .performScrollTo()
      .assertIsDisplayed()
      .assertHeightIsAtLeast(48.dp)
      .performClick()
    composeTestRule.runOnIdle {
      assertEquals(countBeforeReplay + 1, recorder.spokenTexts.count { it == expectedFeedback })
    }
  }

  @Test
  fun guessWhoDescribeSession_autoDisplaysStarterModelWhenVisible() {
    val characters = BuiltInGuessWhoCatalog.getCharacters()
    val sessionState =
      GuessWhoDescribeEngine.showStarterModel(
        GuessWhoDescribeEngine.createSession(characters, Random(42)),
      )

    composeTestRule.setContent {
      AppTheme(layoutType = ScreenLayoutType.EXPANDED) {
        Box(modifier = Modifier.size(width = 1280.dp, height = 800.dp)) {
          GuessWhoDescribeSessionScreen(
            sessionState = sessionState,
            speechPrompter = NoOpSpeechPrompter,
            onAppendTile = {},
            onRemoveTileAt = {},
            onClearTiles = {},
            onCheckDescription = {},
            onNextRound = {},
            onRestartSession = {},
            onNavigateBack = {},
          )
        }
      }
    }

    composeTestRule.onNodeWithTag(GUESS_WHO_DESCRIBE_STARTER_TOGGLE_TAG).assertDoesNotExist()
    composeTestRule.onNodeWithTag(GUESS_WHO_DESCRIBE_STARTER_CARD_TAG).assertIsDisplayed()
    composeTestRule
      .onNodeWithTag(GUESS_WHO_DESCRIBE_STARTER_APPLY_TAG)
      .assertIsDisplayed()
      .assertHeightIsAtLeast(48.dp)
  }

  private class RecordingSpeechPrompter : SpeechPrompter {
    override val isAvailable: Boolean = true
    val spokenTexts = mutableListOf<String>()

    override fun speak(text: String) {
      spokenTexts += text
    }
  }
}
