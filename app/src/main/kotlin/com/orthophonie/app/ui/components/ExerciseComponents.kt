package com.orthophonie.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import com.orthophonie.app.R
import com.orthophonie.app.domain.usecase.AVAILABLE_ROUND_COUNTS
import com.orthophonie.app.ui.theme.AppTheme

internal const val SESSION_LENGTH_SELECTOR_TAG = "session_length_selector"
internal const val SESSION_LENGTH_CHIP_TAG_PREFIX = "session_length_chip_"

@Composable
fun ExerciseFeedbackBanner(
  text: String,
  isPositive: Boolean,
  modifier: Modifier = Modifier,
  onReplayClick: (() -> Unit)? = null,
  replayContentDescription: String? = null,
  replayTestTag: String? = null,
) {
  val spacing = AppTheme.spacing
  val (containerColor, contentColor) =
    with(MaterialTheme.colorScheme) {
      if (isPositive) primaryContainer to onPrimaryContainer else secondaryContainer to onSecondaryContainer
    }
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.medium,
    color = containerColor,
    contentColor = contentColor,
  ) {
    if (onReplayClick == null) {
      Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(horizontal = spacing.md, vertical = spacing.sm),
      )
    } else {
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .padding(start = spacing.md, end = spacing.xs, top = spacing.xs, bottom = spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing.xs),
      ) {
        Text(
          text = text,
          style = MaterialTheme.typography.titleMedium,
          modifier =
            Modifier
              .weight(1f)
              .padding(vertical = spacing.xs),
        )
        IconButton(
          onClick = onReplayClick,
          colors = IconButtonDefaults.iconButtonColors(contentColor = contentColor),
          modifier =
            Modifier
              .widthIn(min = spacing.minTouchTarget)
              .heightIn(min = spacing.minTouchTarget)
              .then(if (replayTestTag != null) Modifier.testTag(replayTestTag) else Modifier),
        ) {
          Icon(
            painter = painterResource(R.drawable.ic_speaker),
            contentDescription = replayContentDescription,
          )
        }
      }
    }
  }
}

@Composable
fun ExerciseBackButton(
  label: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val spacing = AppTheme.spacing
  TextButton(
    onClick = onClick,
    modifier = modifier.heightIn(min = spacing.minTouchTarget),
  ) {
    Icon(
      painter = painterResource(R.drawable.ic_arrow_back),
      contentDescription = null,
    )
    Spacer(modifier = Modifier.width(spacing.xs))
    Text(
      text = label,
      style = MaterialTheme.typography.labelLarge,
    )
  }
}

@Composable
fun <T> ExerciseAdaptiveGrid(
  items: List<T>,
  columns: Int,
  itemGap: Dp,
  modifier: Modifier = Modifier,
  itemContent: @Composable (item: T, modifier: Modifier) -> Unit,
) {
  val safeColumns = columns.coerceAtLeast(1)
  Column(
    modifier = modifier,
    verticalArrangement = Arrangement.spacedBy(itemGap),
  ) {
    items.chunked(safeColumns).forEach { rowItems ->
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(itemGap),
      ) {
        rowItems.forEach { item ->
          itemContent(item, Modifier.weight(1f))
        }
        repeat(safeColumns - rowItems.size) {
          Spacer(modifier = Modifier.weight(1f))
        }
      }
    }
  }
}

/**
 * Reusable dosage picker rendering preset session lengths as accessible Material 3 [FilterChip]s.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SessionLengthSelector(
  selectedRoundCount: Int,
  onSelectRoundCount: (Int) -> Unit,
  modifier: Modifier = Modifier,
  roundCounts: List<Int> = AVAILABLE_ROUND_COUNTS,
) {
  val spacing = AppTheme.spacing
  Column(
    modifier =
      modifier
        .fillMaxWidth()
        .testTag(SESSION_LENGTH_SELECTOR_TAG),
    verticalArrangement = Arrangement.spacedBy(spacing.xs),
  ) {
    Text(
      text = stringResource(R.string.session_length_label),
      style = MaterialTheme.typography.titleSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    FlowRow(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(spacing.sm),
      verticalArrangement = Arrangement.spacedBy(spacing.xs),
    ) {
      roundCounts.forEach { count ->
        val isSelected = count == selectedRoundCount
        val chipLabel = pluralStringResource(R.plurals.session_length_option, count, count)
        val chipCd = pluralStringResource(R.plurals.session_length_option_cd, count, count)
        FilterChip(
          selected = isSelected,
          onClick = { onSelectRoundCount(count) },
          label = {
            Text(
              text = chipLabel,
              style = MaterialTheme.typography.labelLarge,
            )
          },
          leadingIcon =
            if (isSelected) {
              {
                Icon(
                  painter = painterResource(R.drawable.ic_check_circle),
                  contentDescription = null,
                  modifier = Modifier.size(FilterChipDefaults.IconSize),
                )
              }
            } else {
              null
            },
          modifier =
            Modifier
              .widthIn(min = spacing.minTouchTarget)
              .heightIn(min = spacing.minTouchTarget)
              .testTag("$SESSION_LENGTH_CHIP_TAG_PREFIX$count")
              .semantics { contentDescription = chipCd },
        )
      }
    }
  }
}
