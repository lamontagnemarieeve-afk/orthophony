package com.orthophonie.app.ui.screens

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.orthophonie.app.R
import com.orthophonie.app.domain.model.EVALUATION_RECENT_WINDOW_SIZE
import com.orthophonie.app.domain.model.PillarEvaluation
import com.orthophonie.app.domain.model.PillarId
import com.orthophonie.app.ui.ScreenLayoutType
import com.orthophonie.app.ui.components.AppCategoryChip
import com.orthophonie.app.ui.components.AppElevatedCard
import com.orthophonie.app.ui.components.AppSectionHeader
import com.orthophonie.app.ui.components.PillarRadarChartCard
import com.orthophonie.app.ui.components.PillarRadarEntry
import com.orthophonie.app.ui.layout.ScreenContentContainer
import com.orthophonie.app.ui.theme.AppTheme

internal fun pillarCardTag(pillarId: PillarId): String = "profile_pillar_${pillarId.name}"

private val ProgressBarHeight = 10.dp

@Composable
fun ProfileScreen(
  evaluations: List<PillarEvaluation>,
  modifier: Modifier = Modifier,
  contentPadding: PaddingValues = PaddingValues(),
  windowSize: Int = EVALUATION_RECENT_WINDOW_SIZE,
) {
  val isWide = AppTheme.layoutType != ScreenLayoutType.COMPACT
  val spacing = AppTheme.spacing

  ScreenContentContainer(
    modifier = modifier,
    contentPadding = contentPadding,
    verticalArrangement = Arrangement.spacedBy(spacing.sectionGap),
  ) {
    AppSectionHeader(
      title = stringResource(R.string.profile_section_title),
      subtitle = stringResource(R.string.profile_section_subtitle, windowSize),
    )

    val radarEntries =
      evaluations.map { evaluation ->
        PillarRadarEntry(
          label = stringResource(evaluation.pillarId.titleRes()),
          shortLabel = stringResource(evaluation.pillarId.shortTitleRes()),
          percent = evaluation.recentFirstTryPercent,
          fraction = evaluation.recentFirstTryFraction,
        )
      }
    PillarRadarChartCard(
      entries = radarEntries,
      isWide = isWide,
      modifier = Modifier.fillMaxWidth(),
    )

    if (isWide) {
      Column(verticalArrangement = Arrangement.spacedBy(spacing.itemGap)) {
        evaluations.chunked(2).forEach { rowItems ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing.itemGap),
          ) {
            rowItems.forEach { evaluation ->
              PillarEvaluationCard(
                evaluation = evaluation,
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
        evaluations.forEach { evaluation ->
          PillarEvaluationCard(
            evaluation = evaluation,
            modifier = Modifier.fillMaxWidth(),
          )
        }
      }
    }
  }
}

@Composable
private fun PillarEvaluationCard(
  evaluation: PillarEvaluation,
  modifier: Modifier = Modifier,
) {
  val isAvailable = evaluation.pillarId.isCurrentlyAvailable()
  val title = stringResource(evaluation.pillarId.titleRes())
  val percent = evaluation.recentFirstTryPercent
  val fraction = evaluation.recentFirstTryFraction

  AppElevatedCard(
    modifier =
      modifier
        .testTag(pillarCardTag(evaluation.pillarId))
        .semantics(mergeDescendants = true) {},
  ) {
    PillarCardHeader(title = title, isAvailable = isAvailable)
    if (percent != null && fraction != null) {
      PillarEvaluationMetrics(
        title = title,
        percent = percent,
        fraction = fraction,
        evaluation = evaluation,
      )
    } else {
      Text(
        text = stringResource(if (isAvailable) R.string.profile_no_data else R.string.profile_not_available),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun PillarCardHeader(
  title: String,
  isAvailable: Boolean,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = title,
      style = MaterialTheme.typography.titleMedium,
      color = MaterialTheme.colorScheme.onSurface,
      modifier = Modifier.weight(1f),
    )
    AppCategoryChip(
      label = stringResource(if (isAvailable) R.string.profile_badge_available else R.string.profile_badge_soon),
      containerColor =
        if (isAvailable) {
          MaterialTheme.colorScheme.primaryContainer
        } else {
          MaterialTheme.colorScheme.surfaceContainerHighest
        },
      contentColor =
        if (isAvailable) {
          MaterialTheme.colorScheme.onPrimaryContainer
        } else {
          MaterialTheme.colorScheme.onSurfaceVariant
        },
    )
  }
}

@Composable
private fun PillarEvaluationMetrics(
  title: String,
  percent: Int,
  fraction: Float,
  evaluation: PillarEvaluation,
) {
  val progressCd = stringResource(R.string.profile_progress_cd, title, percent)
  Text(
    text = stringResource(R.string.profile_percent_value, percent),
    style = MaterialTheme.typography.headlineMedium,
    color = MaterialTheme.colorScheme.primary,
  )
  LinearProgressIndicator(
    progress = { fraction },
    modifier =
      Modifier
        .fillMaxWidth()
        .height(ProgressBarHeight)
        .semantics { contentDescription = progressCd },
    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
  )
  Text(
    text =
      pluralStringResource(
        R.plurals.profile_recent_summary,
        evaluation.recentRoundCount,
        evaluation.recentFirstTrySuccessCount,
        evaluation.recentRoundCount,
      ),
    style = MaterialTheme.typography.bodyMedium,
    color = MaterialTheme.colorScheme.onSurfaceVariant,
  )
  if (evaluation.allTimeRoundCount > evaluation.recentRoundCount) {
    Text(
      text =
        pluralStringResource(
          R.plurals.profile_all_time_total,
          evaluation.allTimeRoundCount,
          evaluation.allTimeRoundCount,
        ),
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

private fun PillarId.isCurrentlyAvailable(): Boolean = this == PillarId.LEXICON || this == PillarId.MORPHOSYNTAX

@StringRes
private fun PillarId.titleRes(): Int =
  when (this) {
    PillarId.LEXICON -> R.string.pillar_lexicon_title
    PillarId.VERBAL_WORKING_MEMORY -> R.string.pillar_memory_title
    PillarId.METAPHONOLOGY_LITERACY -> R.string.pillar_phonology_literacy_title
    PillarId.MORPHOSYNTAX -> R.string.pillar_morphosyntax_title
    PillarId.PHONOLOGY_INTELLIGIBILITY -> R.string.pillar_phonology_intelligibility_title
    PillarId.PRAGMATICS_PARTICIPATION -> R.string.pillar_pragmatics_participation_title
  }

@StringRes
private fun PillarId.shortTitleRes(): Int =
  when (this) {
    PillarId.LEXICON -> R.string.pillar_lexicon_short
    PillarId.VERBAL_WORKING_MEMORY -> R.string.pillar_memory_short
    PillarId.METAPHONOLOGY_LITERACY -> R.string.pillar_phonology_literacy_short
    PillarId.MORPHOSYNTAX -> R.string.pillar_morphosyntax_short
    PillarId.PHONOLOGY_INTELLIGIBILITY -> R.string.pillar_phonology_intelligibility_short
    PillarId.PRAGMATICS_PARTICIPATION -> R.string.pillar_pragmatics_participation_short
  }

@Preview(name = "Phone", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun ProfileScreenPhonePreview() {
  AppTheme(layoutType = ScreenLayoutType.COMPACT) {
    ProfileScreen(evaluations = previewEvaluations())
  }
}

@Preview(name = "Tablet", showBackground = true, widthDp = 1280, heightDp = 800)
@Composable
private fun ProfileScreenTabletPreview() {
  AppTheme(layoutType = ScreenLayoutType.EXPANDED) {
    ProfileScreen(evaluations = previewEvaluations())
  }
}

private const val PREVIEW_LEXICON_ROUNDS = 12
private const val PREVIEW_LEXICON_SUCCESSES = 10
private const val PREVIEW_MORPHOSYNTAX_RECENT_ROUNDS = 50
private const val PREVIEW_MORPHOSYNTAX_RECENT_SUCCESSES = 31
private const val PREVIEW_MORPHOSYNTAX_TOTAL_ROUNDS = 68
private const val PREVIEW_MORPHOSYNTAX_TOTAL_SUCCESSES = 41

private fun previewEvaluations(): List<PillarEvaluation> =
  listOf(
    PillarEvaluation(
      pillarId = PillarId.LEXICON,
      recentRoundCount = PREVIEW_LEXICON_ROUNDS,
      recentFirstTrySuccessCount = PREVIEW_LEXICON_SUCCESSES,
      allTimeRoundCount = PREVIEW_LEXICON_ROUNDS,
      allTimeFirstTrySuccessCount = PREVIEW_LEXICON_SUCCESSES,
    ),
    PillarEvaluation(PillarId.VERBAL_WORKING_MEMORY, 0, 0, 0, 0),
    PillarEvaluation(PillarId.METAPHONOLOGY_LITERACY, 0, 0, 0, 0),
    PillarEvaluation(
      pillarId = PillarId.MORPHOSYNTAX,
      recentRoundCount = PREVIEW_MORPHOSYNTAX_RECENT_ROUNDS,
      recentFirstTrySuccessCount = PREVIEW_MORPHOSYNTAX_RECENT_SUCCESSES,
      allTimeRoundCount = PREVIEW_MORPHOSYNTAX_TOTAL_ROUNDS,
      allTimeFirstTrySuccessCount = PREVIEW_MORPHOSYNTAX_TOTAL_SUCCESSES,
    ),
    PillarEvaluation(PillarId.PHONOLOGY_INTELLIGIBILITY, 0, 0, 0, 0),
    PillarEvaluation(PillarId.PRAGMATICS_PARTICIPATION, 0, 0, 0, 0),
  )
