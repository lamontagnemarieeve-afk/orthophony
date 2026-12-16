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
import com.orthophonie.app.data.lexicon.BuiltInLexiconCatalog
import com.orthophonie.app.domain.model.LexiconSessionState
import com.orthophonie.app.domain.model.LexiconThemeId
import com.orthophonie.app.domain.model.PillarId
import com.orthophonie.app.domain.repository.LexiconCatalogRepository
import com.orthophonie.app.domain.usecase.LexiconSessionEngine
import com.orthophonie.app.ui.ScreenLayoutType
import com.orthophonie.app.ui.audio.SpeechPrompter
import com.orthophonie.app.ui.audio.rememberFrenchSpeechPrompter
import com.orthophonie.app.ui.components.AppCategoryChip
import com.orthophonie.app.ui.components.AppElevatedCard
import com.orthophonie.app.ui.components.AppPrimaryButton
import com.orthophonie.app.ui.components.AppSectionHeader
import com.orthophonie.app.ui.layout.ScreenContentContainer
import com.orthophonie.app.ui.screens.lexicon.LexiconSessionScreen
import com.orthophonie.app.ui.screens.lexicon.LexiconThemePickerScreen
import com.orthophonie.app.ui.theme.AppTheme
import kotlin.random.Random

internal const val EXERCISES_OPEN_LEXICON_TAG = "exercises_open_lexicon"

private enum class ExercisesSubRoute {
  OVERVIEW,
  LEXICON_THEMES,
  LEXICON_SESSION,
}

private data class ExerciseDomainPreviewItem(
  val pillarId: PillarId,
  @param:StringRes val titleRes: Int,
  @param:StringRes val descriptionRes: Int,
  @param:StringRes val tierLabelRes: Int,
  val isAvailable: Boolean,
)

private val StarterExerciseDomains =
  listOf(
    ExerciseDomainPreviewItem(
      pillarId = PillarId.LEXICON,
      titleRes = R.string.pillar_lexicon_title,
      descriptionRes = R.string.pillar_lexicon_desc,
      tierLabelRes = R.string.exercises_badge_independent,
      isAvailable = true,
    ),
    ExerciseDomainPreviewItem(
      pillarId = PillarId.VERBAL_WORKING_MEMORY,
      titleRes = R.string.pillar_memory_title,
      descriptionRes = R.string.pillar_memory_desc,
      tierLabelRes = R.string.exercises_badge_independent,
      isAvailable = false,
    ),
    ExerciseDomainPreviewItem(
      pillarId = PillarId.METAPHONOLOGY_LITERACY,
      titleRes = R.string.pillar_phonology_literacy_title,
      descriptionRes = R.string.pillar_phonology_literacy_desc,
      tierLabelRes = R.string.exercises_badge_independent,
      isAvailable = false,
    ),
    ExerciseDomainPreviewItem(
      pillarId = PillarId.MORPHOSYNTAX,
      titleRes = R.string.pillar_morphosyntax_title,
      descriptionRes = R.string.pillar_morphosyntax_desc,
      tierLabelRes = R.string.exercises_badge_hybrid,
      isAvailable = false,
    ),
  )

@Composable
fun ExercisesScreen(
  modifier: Modifier = Modifier,
  contentPadding: PaddingValues = PaddingValues(),
  catalogRepository: LexiconCatalogRepository = BuiltInLexiconCatalog,
  speechPrompter: SpeechPrompter = rememberFrenchSpeechPrompter(),
  random: Random = Random.Default,
) {
  var subRouteName by rememberSaveable { mutableStateOf(ExercisesSubRoute.OVERVIEW.name) }
  var activeThemeName by rememberSaveable { mutableStateOf<String?>(null) }

  val subRoute = ExercisesSubRoute.valueOf(subRouteName)
  val activeThemeId = activeThemeName?.let { name -> LexiconThemeId.entries.firstOrNull { it.name == name } }
  val themes = remember(catalogRepository) { catalogRepository.getThemes() }

  var sessionState by remember(activeThemeId) {
    mutableStateOf<LexiconSessionState?>(
      activeThemeId?.let { themeId ->
        catalogRepository.getTheme(themeId)?.let { theme ->
          LexiconSessionEngine.createSession(theme, random)
        }
      },
    )
  }

  BackHandler(enabled = subRoute != ExercisesSubRoute.OVERVIEW) {
    when (subRoute) {
      ExercisesSubRoute.LEXICON_SESSION -> subRouteName = ExercisesSubRoute.LEXICON_THEMES.name
      ExercisesSubRoute.LEXICON_THEMES -> subRouteName = ExercisesSubRoute.OVERVIEW.name
      ExercisesSubRoute.OVERVIEW -> Unit
    }
  }

  when (subRoute) {
    ExercisesSubRoute.OVERVIEW ->
      ExercisesOverviewContent(
        modifier = modifier,
        contentPadding = contentPadding,
        onOpenLexicon = { subRouteName = ExercisesSubRoute.LEXICON_THEMES.name },
      )
    ExercisesSubRoute.LEXICON_THEMES ->
      LexiconThemePickerScreen(
        themes = themes,
        onSelectTheme = { themeId ->
          val theme = catalogRepository.getTheme(themeId) ?: return@LexiconThemePickerScreen
          activeThemeName = themeId.name
          sessionState = LexiconSessionEngine.createSession(theme, random)
          subRouteName = ExercisesSubRoute.LEXICON_SESSION.name
        },
        onNavigateBack = { subRouteName = ExercisesSubRoute.OVERVIEW.name },
        modifier = modifier,
        contentPadding = contentPadding,
      )
    ExercisesSubRoute.LEXICON_SESSION -> {
      val activeSession = sessionState
      if (activeSession == null) {
        subRouteName = ExercisesSubRoute.LEXICON_THEMES.name
      } else {
        LexiconSessionScreen(
          sessionState = activeSession,
          speechPrompter = speechPrompter,
          onSelectOption = { selectedWordId ->
            sessionState = LexiconSessionEngine.submitAnswer(activeSession, selectedWordId).state
          },
          onNextRound = {
            sessionState = LexiconSessionEngine.advanceToNextRound(activeSession)
          },
          onRestartSession = {
            val theme = catalogRepository.getTheme(activeSession.themeId) ?: return@LexiconSessionScreen
            sessionState = LexiconSessionEngine.createSession(theme, random)
          },
          onChangeTheme = {
            subRouteName = ExercisesSubRoute.LEXICON_THEMES.name
          },
          modifier = modifier,
          contentPadding = contentPadding,
        )
      }
    }
  }
}

@Composable
private fun ExercisesOverviewContent(
  modifier: Modifier = Modifier,
  contentPadding: PaddingValues = PaddingValues(),
  onOpenLexicon: () -> Unit,
) {
  val isWide = AppTheme.layoutType != ScreenLayoutType.COMPACT
  val spacing = AppTheme.spacing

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
                onStart = if (item.pillarId == PillarId.LEXICON) onOpenLexicon else null,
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
            onStart = if (item.pillarId == PillarId.LEXICON) onOpenLexicon else null,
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
    if (item.isAvailable && onStart != null) {
      AppPrimaryButton(
        text = stringResource(R.string.exercises_open_lexicon),
        onClick = onStart,
        modifier =
          Modifier
            .fillMaxWidth()
            .testTag(EXERCISES_OPEN_LEXICON_TAG),
      )
    }
  }
}

@Preview(name = "Phone", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun ExercisesScreenPhonePreview() {
  AppTheme(layoutType = ScreenLayoutType.COMPACT) {
    ExercisesOverviewContent(onOpenLexicon = {})
  }
}

@Preview(name = "Tablet", showBackground = true, widthDp = 1280, heightDp = 800)
@Composable
private fun ExercisesScreenTabletPreview() {
  AppTheme(layoutType = ScreenLayoutType.EXPANDED) {
    ExercisesOverviewContent(onOpenLexicon = {})
  }
}
