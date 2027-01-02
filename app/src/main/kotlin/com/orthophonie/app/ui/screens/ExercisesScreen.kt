package com.orthophonie.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import com.orthophonie.app.R
import com.orthophonie.app.domain.model.GuessWhoDescribeSessionState
import com.orthophonie.app.domain.model.GuessWhoSessionState
import com.orthophonie.app.domain.model.GuessWhoVoiceSessionState
import com.orthophonie.app.domain.model.LexiconSessionState
import com.orthophonie.app.domain.model.LexiconThemeId
import com.orthophonie.app.domain.model.PillarId
import com.orthophonie.app.domain.morphosyntax.MorphosyntaxLanguagePack
import com.orthophonie.app.domain.repository.GuessWhoCatalogRepository
import com.orthophonie.app.domain.repository.LexiconCatalogRepository
import com.orthophonie.app.domain.usecase.DEFAULT_ROUND_COUNT
import com.orthophonie.app.domain.usecase.GuessWhoDescribeEngine
import com.orthophonie.app.domain.usecase.GuessWhoSessionEngine
import com.orthophonie.app.domain.usecase.GuessWhoVoiceEngine
import com.orthophonie.app.domain.usecase.LexiconSessionEngine
import com.orthophonie.app.domain.usecase.SessionConfig
import com.orthophonie.app.ui.ScreenLayoutType
import com.orthophonie.app.ui.audio.SpeechPrompter
import com.orthophonie.app.ui.audio.SpeechRecognizerClient
import com.orthophonie.app.ui.components.AppCategoryChip
import com.orthophonie.app.ui.components.AppElevatedCard
import com.orthophonie.app.ui.components.AppPrimaryButton
import com.orthophonie.app.ui.components.AppSectionHeader
import com.orthophonie.app.ui.layout.ScreenContentContainer
import com.orthophonie.app.ui.screens.guesswho.GuessWhoDescribeSessionScreen
import com.orthophonie.app.ui.screens.guesswho.GuessWhoMode
import com.orthophonie.app.ui.screens.guesswho.GuessWhoModePickerScreen
import com.orthophonie.app.ui.screens.guesswho.GuessWhoSessionScreen
import com.orthophonie.app.ui.screens.guesswho.GuessWhoVoiceSessionScreen
import com.orthophonie.app.ui.screens.lexicon.LexiconSessionScreen
import com.orthophonie.app.ui.screens.lexicon.LexiconThemePickerScreen
import com.orthophonie.app.ui.screens.memory.MemorySpanRoute
import com.orthophonie.app.ui.theme.AppTheme
import kotlin.random.Random

internal const val EXERCISES_OPEN_LEXICON_TAG = "exercises_open_lexicon"
internal const val EXERCISES_OPEN_MORPHOSYNTAX_TAG = "exercises_open_morphosyntax"
internal const val EXERCISES_OPEN_MEMORY_TAG = "exercises_open_memory"

private enum class ExercisesSubRoute {
  OVERVIEW,
  LEXICON_THEMES,
  LEXICON_SESSION,
  MORPHOSYNTAX_MODES,
  MORPHOSYNTAX_SESSION,
  MORPHOSYNTAX_DESCRIBE_SESSION,
  MORPHOSYNTAX_VOICE_SESSION,
  MEMORY_SESSION,
}

private data class ExerciseDomainPreviewItem(
  val pillarId: PillarId,
  @param:StringRes val titleRes: Int,
  @param:StringRes val descriptionRes: Int,
  @param:StringRes val tierLabelRes: Int,
  @param:StringRes val actionLabelRes: Int? = null,
  val actionTag: String? = null,
) {
  val isAvailable: Boolean
    get() = pillarId in AvailablePillars
}

/** Pillars that have an exercise to play. The exercise overview and the profile both read this. */
internal val AvailablePillars =
  setOf(PillarId.LEXICON, PillarId.VERBAL_WORKING_MEMORY, PillarId.MORPHOSYNTAX)

private val StarterExerciseDomains =
  listOf(
    ExerciseDomainPreviewItem(
      pillarId = PillarId.LEXICON,
      titleRes = R.string.pillar_lexicon_title,
      descriptionRes = R.string.pillar_lexicon_desc,
      tierLabelRes = R.string.exercises_badge_independent,
      actionLabelRes = R.string.exercises_open_lexicon,
      actionTag = EXERCISES_OPEN_LEXICON_TAG,
    ),
    ExerciseDomainPreviewItem(
      pillarId = PillarId.VERBAL_WORKING_MEMORY,
      titleRes = R.string.pillar_memory_title,
      descriptionRes = R.string.pillar_memory_desc,
      tierLabelRes = R.string.exercises_badge_independent,
      actionLabelRes = R.string.exercises_open_memory,
      actionTag = EXERCISES_OPEN_MEMORY_TAG,
    ),
    ExerciseDomainPreviewItem(
      pillarId = PillarId.METAPHONOLOGY_LITERACY,
      titleRes = R.string.pillar_phonology_literacy_title,
      descriptionRes = R.string.pillar_phonology_literacy_desc,
      tierLabelRes = R.string.exercises_badge_independent,
    ),
    ExerciseDomainPreviewItem(
      pillarId = PillarId.MORPHOSYNTAX,
      titleRes = R.string.pillar_morphosyntax_title,
      descriptionRes = R.string.pillar_morphosyntax_desc,
      tierLabelRes = R.string.exercises_badge_independent,
      actionLabelRes = R.string.exercises_open_morphosyntax,
      actionTag = EXERCISES_OPEN_MORPHOSYNTAX_TAG,
    ),
  )

@Composable
fun ExercisesScreen(
  catalogRepository: LexiconCatalogRepository,
  guessWhoCatalogRepository: GuessWhoCatalogRepository,
  morphosyntaxLanguagePack: MorphosyntaxLanguagePack,
  speechPrompter: SpeechPrompter,
  speechRecognizer: SpeechRecognizerClient,
  modifier: Modifier = Modifier,
  contentPadding: PaddingValues = PaddingValues(),
  selectedRoundCount: Int = DEFAULT_ROUND_COUNT,
  random: Random = Random.Default,
  onRoundEvaluated: (pillarId: PillarId, firstTrySuccess: Boolean) -> Unit = { _, _ -> },
) {
  var subRouteName by rememberSaveable { mutableStateOf(ExercisesSubRoute.OVERVIEW.name) }
  var activeThemeName by rememberSaveable { mutableStateOf<String?>(null) }

  val subRoute = ExercisesSubRoute.valueOf(subRouteName)
  val activeThemeId = activeThemeName?.let { name -> LexiconThemeId.entries.firstOrNull { it.name == name } }
  val themes = remember(catalogRepository) { catalogRepository.getThemes() }
  val guessWhoCharacters = remember(guessWhoCatalogRepository) { guessWhoCatalogRepository.getCharacters() }

  var sessionState by remember(activeThemeId) {
    mutableStateOf<LexiconSessionState?>(
      activeThemeId?.let { themeId ->
        catalogRepository.getTheme(themeId)?.let { theme ->
          LexiconSessionEngine.createSession(
            theme = theme,
            random = random,
            sessionConfig = SessionConfig(roundCount = selectedRoundCount.coerceAtMost(theme.words.size)),
          )
        }
      },
    )
  }

  var guessWhoSessionState by remember {
    mutableStateOf<GuessWhoSessionState?>(null)
  }

  var guessWhoDescribeSessionState by remember {
    mutableStateOf<GuessWhoDescribeSessionState?>(null)
  }

  var guessWhoVoiceSessionState by remember {
    mutableStateOf<GuessWhoVoiceSessionState?>(null)
  }

  BackHandler(enabled = subRoute != ExercisesSubRoute.OVERVIEW) {
    when (subRoute) {
      ExercisesSubRoute.LEXICON_SESSION -> {
        subRouteName = ExercisesSubRoute.LEXICON_THEMES.name
      }

      ExercisesSubRoute.MORPHOSYNTAX_SESSION,
      ExercisesSubRoute.MORPHOSYNTAX_DESCRIBE_SESSION,
      ExercisesSubRoute.MORPHOSYNTAX_VOICE_SESSION,
      -> {
        if (subRoute == ExercisesSubRoute.MORPHOSYNTAX_VOICE_SESSION) {
          speechRecognizer.stopListening()
        }
        subRouteName = ExercisesSubRoute.MORPHOSYNTAX_MODES.name
      }

      ExercisesSubRoute.LEXICON_THEMES,
      ExercisesSubRoute.MORPHOSYNTAX_MODES,
      ExercisesSubRoute.MEMORY_SESSION,
      -> {
        subRouteName = ExercisesSubRoute.OVERVIEW.name
      }

      ExercisesSubRoute.OVERVIEW -> {
        Unit
      }
    }
  }

  when (subRoute) {
    ExercisesSubRoute.OVERVIEW -> {
      ExercisesOverviewContent(
        modifier = modifier,
        contentPadding = contentPadding,
        onOpenLexicon = { subRouteName = ExercisesSubRoute.LEXICON_THEMES.name },
        onOpenMorphosyntax = { subRouteName = ExercisesSubRoute.MORPHOSYNTAX_MODES.name },
        onOpenMemory = { subRouteName = ExercisesSubRoute.MEMORY_SESSION.name },
      )
    }

    ExercisesSubRoute.MEMORY_SESSION -> {
      MemorySpanRoute(
        speechPrompter = speechPrompter,
        selectedRoundCount = selectedRoundCount,
        random = random,
        onRoundEvaluated = onRoundEvaluated,
        onNavigateBack = { subRouteName = ExercisesSubRoute.OVERVIEW.name },
        modifier = modifier,
        contentPadding = contentPadding,
      )
    }

    ExercisesSubRoute.LEXICON_THEMES -> {
      LexiconThemePickerScreen(
        themes = themes,
        onSelectTheme = { themeId ->
          val theme = catalogRepository.getTheme(themeId) ?: return@LexiconThemePickerScreen
          activeThemeName = themeId.name
          sessionState =
            LexiconSessionEngine.createSession(
              theme = theme,
              random = random,
              sessionConfig = SessionConfig(roundCount = selectedRoundCount.coerceAtMost(theme.words.size)),
            )
          subRouteName = ExercisesSubRoute.LEXICON_SESSION.name
        },
        onNavigateBack = { subRouteName = ExercisesSubRoute.OVERVIEW.name },
        selectedRoundCount = selectedRoundCount,
        modifier = modifier,
        contentPadding = contentPadding,
      )
    }

    ExercisesSubRoute.LEXICON_SESSION -> {
      val activeSession = sessionState
      if (activeSession == null) {
        subRouteName = ExercisesSubRoute.LEXICON_THEMES.name
      } else {
        LexiconSessionScreen(
          sessionState = activeSession,
          speechPrompter = speechPrompter,
          onSelectOption = { selectedWordId ->
            val previousRound = activeSession.currentRound
            val result = LexiconSessionEngine.submitAnswer(activeSession, selectedWordId)
            sessionState = result.state
            if (!result.wasIgnored && result.isCorrect && previousRound != null) {
              onRoundEvaluated(PillarId.LEXICON, !previousRound.hadIncorrectAttempt)
            }
          },
          onNextRound = {
            sessionState = LexiconSessionEngine.advanceToNextRound(activeSession)
          },
          onRestartSession = {
            val theme = catalogRepository.getTheme(activeSession.themeId) ?: return@LexiconSessionScreen
            sessionState =
              LexiconSessionEngine.createSession(
                theme = theme,
                random = random,
                sessionConfig = SessionConfig(roundCount = selectedRoundCount.coerceAtMost(theme.words.size)),
              )
          },
          onChangeTheme = {
            subRouteName = ExercisesSubRoute.LEXICON_THEMES.name
          },
          modifier = modifier,
          contentPadding = contentPadding,
        )
      }
    }

    ExercisesSubRoute.MORPHOSYNTAX_MODES -> {
      GuessWhoModePickerScreen(
        onSelectMode = { mode ->
          when (mode) {
            GuessWhoMode.RECEPTIVE -> {
              guessWhoSessionState =
                GuessWhoSessionEngine.createSession(
                  characters = guessWhoCharacters,
                  random = random,
                  sessionConfig =
                    SessionConfig(roundCount = selectedRoundCount.coerceAtMost(guessWhoCharacters.size)),
                )
              subRouteName = ExercisesSubRoute.MORPHOSYNTAX_SESSION.name
            }

            GuessWhoMode.DESCRIBE -> {
              guessWhoDescribeSessionState =
                GuessWhoDescribeEngine.createSession(
                  characters = guessWhoCharacters,
                  random = random,
                  languagePack = morphosyntaxLanguagePack,
                  sessionConfig =
                    SessionConfig(roundCount = selectedRoundCount.coerceAtMost(guessWhoCharacters.size)),
                )
              subRouteName = ExercisesSubRoute.MORPHOSYNTAX_DESCRIBE_SESSION.name
            }

            GuessWhoMode.VOICE -> {
              speechRecognizer.clearSessionData()
              guessWhoVoiceSessionState =
                GuessWhoVoiceEngine.createSession(
                  characters = guessWhoCharacters,
                  random = random,
                  languagePack = morphosyntaxLanguagePack,
                )
              subRouteName = ExercisesSubRoute.MORPHOSYNTAX_VOICE_SESSION.name
            }
          }
        },
        onNavigateBack = { subRouteName = ExercisesSubRoute.OVERVIEW.name },
        modifier = modifier,
        contentPadding = contentPadding,
      )
    }

    ExercisesSubRoute.MORPHOSYNTAX_SESSION -> {
      val activeGuessWho =
        guessWhoSessionState
          ?: GuessWhoSessionEngine
            .createSession(
              characters = guessWhoCharacters,
              random = random,
              sessionConfig =
                SessionConfig(roundCount = selectedRoundCount.coerceAtMost(guessWhoCharacters.size)),
            ).also {
              guessWhoSessionState = it
            }
      GuessWhoSessionScreen(
        sessionState = activeGuessWho,
        speechPrompter = speechPrompter,
        onSelectCharacter = { selectedId ->
          val previousRound = activeGuessWho.currentRound
          val result = GuessWhoSessionEngine.submitAnswer(activeGuessWho, selectedId)
          guessWhoSessionState = result.state
          if (!result.wasIgnored && result.isCorrect && previousRound != null) {
            onRoundEvaluated(PillarId.MORPHOSYNTAX, !previousRound.hadIncorrectAttempt)
          }
        },
        onNextRound = {
          guessWhoSessionState = GuessWhoSessionEngine.advanceToNextRound(activeGuessWho)
        },
        onRestartSession = {
          guessWhoSessionState =
            GuessWhoSessionEngine.createSession(
              characters = guessWhoCharacters,
              random = random,
              sessionConfig =
                SessionConfig(roundCount = selectedRoundCount.coerceAtMost(guessWhoCharacters.size)),
            )
        },
        onNavigateBack = { subRouteName = ExercisesSubRoute.MORPHOSYNTAX_MODES.name },
        modifier = modifier,
        contentPadding = contentPadding,
      )
    }

    ExercisesSubRoute.MORPHOSYNTAX_DESCRIBE_SESSION -> {
      val activeDescribe =
        guessWhoDescribeSessionState
          ?: GuessWhoDescribeEngine
            .createSession(
              characters = guessWhoCharacters,
              random = random,
              languagePack = morphosyntaxLanguagePack,
              sessionConfig =
                SessionConfig(roundCount = selectedRoundCount.coerceAtMost(guessWhoCharacters.size)),
            ).also {
              guessWhoDescribeSessionState = it
            }
      GuessWhoDescribeSessionScreen(
        sessionState = activeDescribe,
        speechPrompter = speechPrompter,
        tileBankGroups = morphosyntaxLanguagePack.descriptionGrammar.tileBankGroups,
        starterModelTiles =
          activeDescribe.currentRound
            ?.let { round ->
              morphosyntaxLanguagePack.descriptionGrammar.starterModelFor(round.targetCharacter)
            }.orEmpty(),
        onAppendTile = { tileId ->
          guessWhoDescribeSessionState = GuessWhoDescribeEngine.appendTile(activeDescribe, tileId)
        },
        onRemoveTileAt = { index ->
          guessWhoDescribeSessionState = GuessWhoDescribeEngine.removeTileAt(activeDescribe, index)
        },
        onClearTiles = {
          guessWhoDescribeSessionState = GuessWhoDescribeEngine.clearTiles(activeDescribe)
        },
        onShowStarterModel = {
          guessWhoDescribeSessionState = GuessWhoDescribeEngine.showStarterModel(activeDescribe)
        },
        onApplyStarterModel = {
          guessWhoDescribeSessionState =
            GuessWhoDescribeEngine.applyStarterModel(activeDescribe, morphosyntaxLanguagePack)
        },
        onCheckDescription = {
          val previousRound = activeDescribe.currentRound
          val result = GuessWhoDescribeEngine.submitDescription(activeDescribe, morphosyntaxLanguagePack)
          guessWhoDescribeSessionState = result.state
          if (!result.wasIgnored && result.isUniqueSuccess && previousRound != null) {
            onRoundEvaluated(PillarId.MORPHOSYNTAX, !previousRound.hadIncorrectAttempt)
          }
        },
        onNextRound = {
          guessWhoDescribeSessionState = GuessWhoDescribeEngine.advanceToNextRound(activeDescribe)
        },
        onRestartSession = {
          guessWhoDescribeSessionState =
            GuessWhoDescribeEngine.createSession(
              characters = guessWhoCharacters,
              random = random,
              languagePack = morphosyntaxLanguagePack,
              sessionConfig =
                SessionConfig(roundCount = selectedRoundCount.coerceAtMost(guessWhoCharacters.size)),
            )
        },
        onNavigateBack = { subRouteName = ExercisesSubRoute.MORPHOSYNTAX_MODES.name },
        modifier = modifier,
        contentPadding = contentPadding,
      )
    }

    ExercisesSubRoute.MORPHOSYNTAX_VOICE_SESSION -> {
      val activeVoice =
        guessWhoVoiceSessionState
          ?: GuessWhoVoiceEngine
            .createSession(
              characters = guessWhoCharacters,
              random = random,
              languagePack = morphosyntaxLanguagePack,
            ).also {
              guessWhoVoiceSessionState = it
            }
      GuessWhoVoiceSessionScreen(
        sessionState = activeVoice,
        speechPrompter = speechPrompter,
        speechRecognizer = speechRecognizer,
        onSubmitTranscript = { transcript ->
          val latest = guessWhoVoiceSessionState ?: activeVoice
          val previousRound = latest.currentRound
          val result = GuessWhoVoiceEngine.submitTranscript(latest, transcript, morphosyntaxLanguagePack)
          guessWhoVoiceSessionState = result.state
          if (!result.wasIgnored && result.isUniqueSuccess && previousRound != null) {
            onRoundEvaluated(PillarId.MORPHOSYNTAX, !previousRound.hadIncorrectAttempt)
          }
        },
        onNextRound = {
          val latest = guessWhoVoiceSessionState ?: activeVoice
          val round = latest.currentRound
          if (round != null && !round.isCompleted && round.hadIncorrectAttempt) {
            onRoundEvaluated(PillarId.MORPHOSYNTAX, false)
          }
          guessWhoVoiceSessionState = GuessWhoVoiceEngine.advanceToNextRound(latest)
        },
        onRestartSession = {
          guessWhoVoiceSessionState =
            GuessWhoVoiceEngine.createSession(
              characters = guessWhoCharacters,
              random = random,
              languagePack = morphosyntaxLanguagePack,
            )
        },
        onNavigateBack = { subRouteName = ExercisesSubRoute.MORPHOSYNTAX_MODES.name },
        modifier = modifier,
        contentPadding = contentPadding,
      )
    }
  }
}

@Composable
private fun ExercisesOverviewContent(
  modifier: Modifier = Modifier,
  contentPadding: PaddingValues = PaddingValues(),
  onOpenLexicon: () -> Unit,
  onOpenMorphosyntax: () -> Unit,
  onOpenMemory: () -> Unit,
) {
  val isWide = AppTheme.layoutType != ScreenLayoutType.COMPACT
  val spacing = AppTheme.spacing
  val actionForPillar: (PillarId) -> (() -> Unit)? = { pillarId ->
    when (pillarId) {
      PillarId.LEXICON -> onOpenLexicon
      PillarId.MORPHOSYNTAX -> onOpenMorphosyntax
      PillarId.VERBAL_WORKING_MEMORY -> onOpenMemory
      else -> null
    }
  }

  ScreenContentContainer(
    modifier = modifier,
    contentPadding = contentPadding,
    verticalArrangement = Arrangement.spacedBy(spacing.sectionGap),
  ) {
    AppSectionHeader(
      title = stringResource(R.string.exercises_section_title),
      subtitle = stringResource(R.string.exercises_section_subtitle),
    )

    if (isWide) {
      Column(verticalArrangement = Arrangement.spacedBy(spacing.itemGap)) {
        StarterExerciseDomains.chunked(2).forEach { rowItems ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing.itemGap),
          ) {
            rowItems.forEach { item ->
              ExerciseDomainCard(
                item = item,
                onStart = actionForPillar(item.pillarId),
                modifier = Modifier.weight(1f),
              )
            }
            if (rowItems.size == 1) {
              Spacer(modifier = Modifier.weight(1f))
            }
          }
        }
      }
    } else {
      Column(verticalArrangement = Arrangement.spacedBy(spacing.itemGap)) {
        StarterExerciseDomains.forEach { item ->
          ExerciseDomainCard(
            item = item,
            onStart = actionForPillar(item.pillarId),
            modifier = Modifier.fillMaxWidth(),
          )
        }
      }
    }
  }
}

@Composable
private fun ExerciseDomainCard(
  item: ExerciseDomainPreviewItem,
  onStart: (() -> Unit)?,
  modifier: Modifier = Modifier,
) {
  val spacing = AppTheme.spacing
  AppElevatedCard(
    modifier = modifier.semantics(mergeDescendants = !item.isAvailable) {},
  ) {
    Row(horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
      AppCategoryChip(label = stringResource(item.tierLabelRes))
      AppCategoryChip(
        label =
          stringResource(
            if (item.isAvailable) R.string.exercises_badge_available else R.string.exercises_badge_soon,
          ),
        containerColor =
          if (item.isAvailable) {
            MaterialTheme.colorScheme.primaryContainer
          } else {
            MaterialTheme.colorScheme.surfaceContainerHighest
          },
        contentColor =
          if (item.isAvailable) {
            MaterialTheme.colorScheme.onPrimaryContainer
          } else {
            MaterialTheme.colorScheme.onSurfaceVariant
          },
      )
    }
    Text(
      text = stringResource(item.titleRes),
      style = MaterialTheme.typography.titleMedium,
      color = MaterialTheme.colorScheme.onSurface,
    )
    Text(
      text = stringResource(item.descriptionRes),
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    val actionLabelRes = item.actionLabelRes
    val actionTag = item.actionTag
    if (item.isAvailable && onStart != null && actionLabelRes != null && actionTag != null) {
      AppPrimaryButton(
        text = stringResource(actionLabelRes),
        onClick = onStart,
        modifier =
          Modifier
            .fillMaxWidth()
            .testTag(actionTag),
      )
    }
  }
}

@Preview(name = "Phone", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun ExercisesScreenPhonePreview() {
  AppTheme(layoutType = ScreenLayoutType.COMPACT) {
    ExercisesOverviewContent(onOpenLexicon = {}, onOpenMorphosyntax = {}, onOpenMemory = {})
  }
}

@Preview(name = "Tablet", showBackground = true, widthDp = 1280, heightDp = 800)
@Composable
private fun ExercisesScreenTabletPreview() {
  AppTheme(layoutType = ScreenLayoutType.EXPANDED) {
    ExercisesOverviewContent(onOpenLexicon = {}, onOpenMorphosyntax = {}, onOpenMemory = {})
  }
}
