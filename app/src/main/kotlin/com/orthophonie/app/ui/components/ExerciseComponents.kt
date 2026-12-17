package com.orthophonie.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import com.orthophonie.app.R
import com.orthophonie.app.ui.theme.AppTheme

@Composable
fun ExerciseFeedbackBanner(
  text: String,
  isPositive: Boolean,
  modifier: Modifier = Modifier,
) {
  val spacing = AppTheme.spacing
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.medium,
    color =
      if (isPositive) {
        MaterialTheme.colorScheme.primaryContainer
      } else {
        MaterialTheme.colorScheme.secondaryContainer
      },
    contentColor =
      if (isPositive) {
        MaterialTheme.colorScheme.onPrimaryContainer
      } else {
        MaterialTheme.colorScheme.onSecondaryContainer
      },
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.titleMedium,
      modifier = Modifier.padding(horizontal = spacing.md, vertical = spacing.sm),
    )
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
