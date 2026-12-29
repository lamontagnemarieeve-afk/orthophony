package com.orthophonie.app.ui.screens.guesswho

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.orthophonie.app.R
import com.orthophonie.app.domain.usecase.DEFAULT_ROUND_COUNT
import com.orthophonie.app.ui.ScreenLayoutType
import com.orthophonie.app.ui.components.AppCategoryChip
import com.orthophonie.app.ui.components.AppElevatedCard
import com.orthophonie.app.ui.components.AppPrimaryButton
import com.orthophonie.app.ui.components.AppSectionHeader
import com.orthophonie.app.ui.components.ExerciseAdaptiveGrid
import com.orthophonie.app.ui.components.ExerciseBackButton
import com.orthophonie.app.ui.components.SessionLengthSelector
import com.orthophonie.app.ui.layout.ScreenContentContainer
import com.orthophonie.app.ui.theme.AppTheme

internal const val GUESS_WHO_MODE_RECEPTIVE_TAG = "guess_who_mode_receptive"
internal const val GUESS_WHO_MODE_DESCRIBE_TAG = "guess_who_mode_describe"
internal const val GUESS_WHO_MODE_VOICE_TAG = "guess_who_mode_voice"

enum class GuessWhoMode {
  RECEPTIVE,
  DESCRIBE,
  VOICE,
}

private data class GuessWhoModeItem(
  val mode: GuessWhoMode,
  @param:StringRes val badgeRes: Int,
  @param:StringRes val titleRes: Int,
  @param:StringRes val descriptionRes: Int,
  @param:StringRes val actionRes: Int,
  val testTag: String,
)

private val GuessWhoModes =
  listOf(
    GuessWhoModeItem(
      mode = GuessWhoMode.RECEPTIVE,
      badgeRes = R.string.guess_who_mode_receptive_badge,
      titleRes = R.string.guess_who_mode_receptive_title,
      descriptionRes = R.string.guess_who_mode_receptive_desc,
      actionRes = R.string.guess_who_mode_receptive_action,
      testTag = GUESS_WHO_MODE_RECEPTIVE_TAG,
    ),
    GuessWhoModeItem(
      mode = GuessWhoMode.DESCRIBE,
      badgeRes = R.string.guess_who_mode_describe_badge,
      titleRes = R.string.guess_who_mode_describe_title,
      descriptionRes = R.string.guess_who_mode_describe_desc,
      actionRes = R.string.guess_who_mode_describe_action,
      testTag = GUESS_WHO_MODE_DESCRIBE_TAG,
    ),
    GuessWhoModeItem(
      mode = GuessWhoMode.VOICE,
      badgeRes = R.string.guess_who_mode_voice_badge,
      titleRes = R.string.guess_who_mode_voice_title,
      descriptionRes = R.string.guess_who_mode_voice_desc,
      actionRes = R.string.guess_who_mode_voice_action,
      testTag = GUESS_WHO_MODE_VOICE_TAG,
    ),
  )

@Composable
fun GuessWhoModePickerScreen(
  onSelectMode: (GuessWhoMode) -> Unit,
  onNavigateBack: () -> Unit,
  modifier: Modifier = Modifier,
  contentPadding: PaddingValues = PaddingValues(),
  selectedRoundCount: Int = DEFAULT_ROUND_COUNT,
  onSelectRoundCount: (Int) -> Unit = {},
) {
  val isWide = AppTheme.layoutType != ScreenLayoutType.COMPACT
  val spacing = AppTheme.spacing

  ScreenContentContainer(
    modifier = modifier,
    contentPadding = contentPadding,
    verticalArrangement = Arrangement.spacedBy(spacing.sectionGap),
  ) {
    ExerciseBackButton(
      label = stringResource(R.string.guess_who_back_to_exercises),
      onClick = onNavigateBack,
    )

    AppSectionHeader(
      title = stringResource(R.string.guess_who_hub_title),
      subtitle = stringResource(R.string.guess_who_hub_subtitle),
    )

    SessionLengthSelector(
      selectedRoundCount = selectedRoundCount,
      onSelectRoundCount = onSelectRoundCount,
    )

    ExerciseAdaptiveGrid(
      items = GuessWhoModes,
      columns = if (isWide) 2 else 1,
      itemGap = spacing.itemGap,
    ) { item, itemModifier ->
      AppElevatedCard(modifier = itemModifier) {
        AppCategoryChip(
          label = stringResource(item.badgeRes),
          containerColor = MaterialTheme.colorScheme.primaryContainer,
          contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        )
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
        AppPrimaryButton(
          text = stringResource(item.actionRes),
          onClick = { onSelectMode(item.mode) },
          modifier =
            Modifier
              .fillMaxWidth()
              .testTag(item.testTag),
        )
      }
    }
  }
}

@Preview(name = "Guess Who Modes - Phone", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun GuessWhoModePickerPhonePreview() {
  AppTheme(layoutType = ScreenLayoutType.COMPACT) {
    GuessWhoModePickerScreen(onSelectMode = {}, onNavigateBack = {})
  }
}

@Preview(name = "Guess Who Modes - Tablet", showBackground = true, widthDp = 1280, heightDp = 800)
@Composable
private fun GuessWhoModePickerTabletPreview() {
  AppTheme(layoutType = ScreenLayoutType.EXPANDED) {
    GuessWhoModePickerScreen(onSelectMode = {}, onNavigateBack = {})
  }
}
