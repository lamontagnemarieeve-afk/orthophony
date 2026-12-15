package com.orthophonie.app.ui.screens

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
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import com.orthophonie.app.R
import com.orthophonie.app.ui.ScreenLayoutType
import com.orthophonie.app.ui.components.AppCategoryChip
import com.orthophonie.app.ui.components.AppElevatedCard
import com.orthophonie.app.ui.components.AppSectionHeader
import com.orthophonie.app.ui.layout.ScreenContentContainer
import com.orthophonie.app.ui.theme.AppTheme

private data class ExerciseDomainPreviewItem(
  @param:StringRes val titleRes: Int,
  @param:StringRes val descriptionRes: Int,
  @param:StringRes val tierLabelRes: Int,
)

private val StarterExerciseDomains =
  listOf(
    ExerciseDomainPreviewItem(
      titleRes = R.string.pillar_lexicon_title,
      descriptionRes = R.string.pillar_lexicon_desc,
      tierLabelRes = R.string.exercises_badge_independent,
    ),
    ExerciseDomainPreviewItem(
      titleRes = R.string.pillar_memory_title,
      descriptionRes = R.string.pillar_memory_desc,
      tierLabelRes = R.string.exercises_badge_independent,
    ),
    ExerciseDomainPreviewItem(
      titleRes = R.string.pillar_phonology_literacy_title,
      descriptionRes = R.string.pillar_phonology_literacy_desc,
      tierLabelRes = R.string.exercises_badge_independent,
    ),
    ExerciseDomainPreviewItem(
      titleRes = R.string.pillar_morphosyntax_title,
      descriptionRes = R.string.pillar_morphosyntax_desc,
      tierLabelRes = R.string.exercises_badge_hybrid,
    ),
  )

@Composable
fun ExercisesScreen(
  modifier: Modifier = Modifier,
  contentPadding: PaddingValues = PaddingValues(),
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
  modifier: Modifier = Modifier,
) {
  AppElevatedCard(
    modifier = modifier.semantics(mergeDescendants = true) {},
  ) {
    AppCategoryChip(label = stringResource(item.tierLabelRes))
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
  }
}

@Preview(name = "Phone", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun ExercisesScreenPhonePreview() {
  AppTheme(layoutType = ScreenLayoutType.COMPACT) {
    ExercisesScreen()
  }
}

@Preview(name = "Tablet", showBackground = true, widthDp = 1280, heightDp = 800)
@Composable
private fun ExercisesScreenTabletPreview() {
  AppTheme(layoutType = ScreenLayoutType.EXPANDED) {
    ExercisesScreen()
  }
}
