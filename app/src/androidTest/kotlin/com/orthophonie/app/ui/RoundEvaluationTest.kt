package com.orthophonie.app.ui

import android.Manifest
import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performSemanticsAction
import androidx.test.platform.app.InstrumentationRegistry
import com.orthophonie.app.R
import com.orthophonie.app.data.guesswho.BuiltInGuessWhoCatalog
import com.orthophonie.app.data.lexicon.BuiltInLexiconCatalog
import com.orthophonie.app.domain.model.CharacterGender
import com.orthophonie.app.domain.model.DescriptionTileId
import com.orthophonie.app.domain.model.GuessWhoCharacter
import com.orthophonie.app.domain.model.HairColor
import com.orthophonie.app.domain.model.PillarId
import com.orthophonie.app.domain.morphosyntax.FrenchMorphosyntaxPack
import com.orthophonie.app.domain.usecase.GuessWhoDescribeEngine
import com.orthophonie.app.domain.usecase.GuessWhoSessionEngine
import com.orthophonie.app.domain.usecase.GuessWhoVoiceEngine
import com.orthophonie.app.domain.usecase.LexiconSessionEngine
import com.orthophonie.app.ui.audio.NoOpSpeechPrompter
import com.orthophonie.app.ui.audio.NoOpSpeechRecognizerClient
import com.orthophonie.app.ui.audio.SpeechRecognizerClient
import com.orthophonie.app.ui.screens.EXERCISES_OPEN_LEXICON_TAG
import com.orthophonie.app.ui.screens.EXERCISES_OPEN_MORPHOSYNTAX_TAG
import com.orthophonie.app.ui.screens.ExercisesScreen
import com.orthophonie.app.ui.screens.ExercisesViewModel
import com.orthophonie.app.ui.screens.guesswho.GUESS_WHO_DESCRIBE_CHECK_TAG
import com.orthophonie.app.ui.screens.guesswho.GUESS_WHO_DESCRIBE_NEXT_TAG
import com.orthophonie.app.ui.screens.guesswho.GUESS_WHO_DESCRIBE_PLACED_TAG_PREFIX
import com.orthophonie.app.ui.screens.guesswho.GUESS_WHO_DESCRIBE_TILE_TAG_PREFIX
import com.orthophonie.app.ui.screens.guesswho.GUESS_WHO_MODE_DESCRIBE_TAG
import com.orthophonie.app.ui.screens.guesswho.GUESS_WHO_MODE_RECEPTIVE_TAG
import com.orthophonie.app.ui.screens.guesswho.GUESS_WHO_MODE_VOICE_TAG
import com.orthophonie.app.ui.screens.guesswho.GUESS_WHO_NEXT_BUTTON_TAG
import com.orthophonie.app.ui.screens.guesswho.GUESS_WHO_OPTION_TAG_PREFIX
import com.orthophonie.app.ui.screens.guesswho.GUESS_WHO_VOICE_MIC_TAG
import com.orthophonie.app.ui.screens.guesswho.GUESS_WHO_VOICE_NEXT_TAG
import com.orthophonie.app.ui.screens.lexicon.LEXICON_NEXT_BUTTON_TAG
import com.orthophonie.app.ui.screens.lexicon.LEXICON_OPTION_TAG_PREFIX
import com.orthophonie.app.ui.theme.AppTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import kotlin.random.Random

/** What each exercise reports to the caregiver profile: one result per round, first try or not. */
class RoundEvaluationTest {
  @get:Rule
  val composeTestRule = createAndroidComposeRule<ComponentActivity>()

  private val exercisesViewModel = ExercisesViewModel()

  private val characters = BuiltInGuessWhoCatalog.getCharacters()
  private val evaluated = mutableListOf<Pair<PillarId, Boolean>>()

  @Test
  fun lexicon_reportsAssistedThenFirstTrySuccess() {
    // The screen gets the same seed. Picking a theme builds the session twice (the click handler,
    // then remember(activeThemeId)), so the one on screen is the second draw.
    val theme = BuiltInLexiconCatalog.getThemes().first()
    val random = Random(SEED)
    LexiconSessionEngine.createSession(theme, random)
    val rounds = LexiconSessionEngine.createSession(theme, random).rounds
    showExercises()
    click(EXERCISES_OPEN_LEXICON_TAG)
    val start =
      composeTestRule.activity.getString(R.string.lexicon_start_theme, LexiconSessionEngine.newWordCount(6))
    composeTestRule.onAllNodesWithText(start).onFirst().performSemanticsAction(SemanticsActions.OnClick)

    val target = rounds[0].prompt.targetWordId
    val wrong = rounds[0].options.first { it.wordId != target }.wordId
    click("$LEXICON_OPTION_TAG_PREFIX${wrong.name}")
    assertReported()
    click("$LEXICON_OPTION_TAG_PREFIX${target.name}")
    assertReported(PillarId.LEXICON to false)

    click(LEXICON_NEXT_BUTTON_TAG)
    click("$LEXICON_OPTION_TAG_PREFIX${rounds[1].prompt.targetWordId.name}")
    assertReported(PillarId.LEXICON to false, PillarId.LEXICON to true)
  }

  @Test
  fun receptive_reportsAssistedThenFirstTrySuccess() {
    val rounds = GuessWhoSessionEngine.createSession(characters, Random(SEED)).rounds
    showExercises()
    openMode(GUESS_WHO_MODE_RECEPTIVE_TAG)

    val target = rounds[0].prompt.targetCharacter.id
    val wrong = rounds[0].options.first { it.id != target }.id
    click("$GUESS_WHO_OPTION_TAG_PREFIX${wrong.name}")
    assertReported()
    click("$GUESS_WHO_OPTION_TAG_PREFIX${target.name}")
    assertReported(PillarId.MORPHOSYNTAX to false)

    click(GUESS_WHO_NEXT_BUTTON_TAG)
    click("$GUESS_WHO_OPTION_TAG_PREFIX${rounds[1].prompt.targetCharacter.id.name}")
    assertReported(PillarId.MORPHOSYNTAX to false, PillarId.MORPHOSYNTAX to true)
  }

  @Test
  fun describe_reportsAssistedThenFirstTrySuccess() {
    val rounds = GuessWhoDescribeEngine.createSession(characters, Random(SEED)).rounds
    showExercises()
    openMode(GUESS_WHO_MODE_DESCRIBE_TAG)

    click("$GUESS_WHO_DESCRIBE_TILE_TAG_PREFIX${DescriptionTileId.VERB_HAS.name}")
    click(GUESS_WHO_DESCRIBE_CHECK_TAG)
    assertReported()
    click("${GUESS_WHO_DESCRIBE_PLACED_TAG_PREFIX}0")
    describe(rounds[0].targetCharacter)
    assertReported(PillarId.MORPHOSYNTAX to false)

    click(GUESS_WHO_DESCRIBE_NEXT_TAG)
    describe(rounds[1].targetCharacter)
    assertReported(PillarId.MORPHOSYNTAX to false, PillarId.MORPHOSYNTAX to true)
  }

  @Test
  fun voice_reportsSuccessAndAttemptedSkipButNotUntriedSkip() {
    InstrumentationRegistry.getInstrumentation().run {
      uiAutomation.grantRuntimePermission(targetContext.packageName, Manifest.permission.RECORD_AUDIO)
    }
    var transcript = ""
    val recognizer =
      object : SpeechRecognizerClient by NoOpSpeechRecognizerClient {
        override fun startListening(onFinalResult: (String) -> Unit) = onFinalResult(transcript)
      }
    val target = GuessWhoVoiceEngine.createSession(characters, Random(SEED)).rounds[0].targetCharacter
    showExercises(recognizer)
    openMode(GUESS_WHO_MODE_VOICE_TAG)

    transcript = spokenDescription(target)
    click(GUESS_WHO_VOICE_MIC_TAG)
    assertReported(PillarId.MORPHOSYNTAX to true)
    click(GUESS_WHO_VOICE_NEXT_TAG)
    assertReported(PillarId.MORPHOSYNTAX to true)

    // Skipping an untried round reports nothing.
    click(GUESS_WHO_VOICE_NEXT_TAG)
    assertReported(PillarId.MORPHOSYNTAX to true)

    transcript = "bonjour"
    click(GUESS_WHO_VOICE_MIC_TAG)
    click(GUESS_WHO_VOICE_NEXT_TAG)
    assertReported(PillarId.MORPHOSYNTAX to true, PillarId.MORPHOSYNTAX to false)
  }

  private fun showExercises(recognizer: SpeechRecognizerClient = NoOpSpeechRecognizerClient) {
    composeTestRule.setContent {
      AppTheme(layoutType = ScreenLayoutType.COMPACT) {
        ExercisesScreen(
          catalogRepository = BuiltInLexiconCatalog,
          guessWhoCatalogRepository = BuiltInGuessWhoCatalog,
          morphosyntaxLanguagePack = FrenchMorphosyntaxPack,
          speechPrompter = NoOpSpeechPrompter,
          speechRecognizer = recognizer,
          viewModel = exercisesViewModel,
          random = Random(SEED),
          onRoundEvaluated = { pillarId, firstTry -> evaluated += pillarId to firstTry },
        )
      }
    }
  }

  private fun openMode(modeTag: String) {
    click(EXERCISES_OPEN_MORPHOSYNTAX_TAG)
    click(modeTag)
  }

  // Semantics click: works for off-screen controls on any device size.
  private fun click(tag: String) {
    composeTestRule.onNodeWithTag(tag).performSemanticsAction(SemanticsActions.OnClick)
  }

  private fun assertReported(vararg expected: Pair<PillarId, Boolean>) {
    composeTestRule.runOnIdle { assertEquals(expected.toList(), evaluated) }
  }

  private fun describe(target: GuessWhoCharacter) {
    val tiles =
      buildList {
        add(
          if (target.gender == CharacterGender.MASCULINE) {
            DescriptionTileId.SUBJECT_HE
          } else {
            DescriptionTileId.SUBJECT_SHE
          },
        )
        add(DescriptionTileId.VERB_HAS)
        add(
          if (target.hairColor == HairColor.BLOND) {
            DescriptionTileId.TRAIT_BLOND_HAIR
          } else {
            DescriptionTileId.TRAIT_BROWN_HAIR
          },
        )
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
    tiles.forEach { click("$GUESS_WHO_DESCRIBE_TILE_TAG_PREFIX${it.name}") }
    click(GUESS_WHO_DESCRIBE_CHECK_TAG)
  }

  private fun spokenDescription(target: GuessWhoCharacter): String {
    val subject = if (target.gender == CharacterGender.MASCULINE) "il" else "elle"
    val hair = if (target.hairColor == HairColor.BLOND) "les cheveux blonds" else "les cheveux bruns"
    val glasses = if (target.hasGlasses) "avec des lunettes" else "sans lunettes"
    val hat = if (target.hasHat) "avec un chapeau" else "sans chapeau"
    return "$subject a $hair, $glasses et $hat"
  }

  private companion object {
    const val SEED = 42
  }
}
