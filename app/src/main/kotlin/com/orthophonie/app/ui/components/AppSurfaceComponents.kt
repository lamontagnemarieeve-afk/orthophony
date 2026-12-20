package com.orthophonie.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.orthophonie.app.ui.theme.AppTheme

/**
 * Accessible section heading with [heading] semantics for TalkBack navigation.
 */
@Composable
fun AppSectionHeader(
  title: String,
  modifier: Modifier = Modifier,
  subtitle: String? = null,
) {
  val spacing = AppTheme.spacing
  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(spacing.xxs),
  ) {
    Text(
      text = title,
      style = MaterialTheme.typography.titleLarge,
      color = MaterialTheme.colorScheme.onSurface,
      modifier = Modifier.semantics { heading() },
    )
    if (!subtitle.isNullOrBlank()) {
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

/**
 * Elevated surface card enforcing consistent [AppTheme.spacing.cardPadding] and shape hierarchy.
 */
@Composable
fun AppElevatedCard(
  modifier: Modifier = Modifier,
  containerColor: Color = MaterialTheme.colorScheme.surfaceContainerLow,
  content: @Composable ColumnScope.() -> Unit,
) {
  val spacing = AppTheme.spacing
  ElevatedCard(
    modifier = modifier,
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.elevatedCardColors(containerColor = containerColor),
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .padding(spacing.cardPadding),
      verticalArrangement = Arrangement.spacedBy(spacing.sm),
      content = content,
    )
  }
}

/**
 * Outlined card enforcing consistent [AppTheme.spacing.cardPadding] and shape hierarchy.
 */
@Composable
fun AppOutlinedCard(
  modifier: Modifier = Modifier,
  content: @Composable ColumnScope.() -> Unit,
) {
  val spacing = AppTheme.spacing
  OutlinedCard(
    modifier = modifier,
    shape = MaterialTheme.shapes.large,
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .padding(spacing.cardPadding),
      verticalArrangement = Arrangement.spacedBy(spacing.sm),
      content = content,
    )
  }
}

/**
 * Primary action button guaranteeing at least [AppTheme.spacing.minTouchTarget] (`48.dp`) height.
 */
@Composable
fun AppPrimaryButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
) {
  val spacing = AppTheme.spacing
  Button(
    onClick = onClick,
    enabled = enabled,
    modifier = modifier.heightIn(min = spacing.minTouchTarget),
    shape = MaterialTheme.shapes.medium,
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelLarge,
    )
  }
}

/**
 * Compact pill badge used to label metadata (e.g., autonomy tier) with high-contrast colors.
 */
@Composable
fun AppCategoryChip(
  label: String,
  modifier: Modifier = Modifier,
  containerColor: Color = MaterialTheme.colorScheme.secondaryContainer,
  contentColor: Color = MaterialTheme.colorScheme.onSecondaryContainer,
) {
  val spacing = AppTheme.spacing
  Surface(
    modifier = modifier,
    shape = MaterialTheme.shapes.small,
    color = containerColor,
    contentColor = contentColor,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      modifier = Modifier.padding(horizontal = spacing.sm, vertical = spacing.xxs),
    )
  }
}

/**
 * Responsive row that places two equal-weight panes side by side on wide screens
 * or stacks them vertically on compact screens.
 */
@Composable
fun AdaptiveTwoPane(
  isWide: Boolean,
  modifier: Modifier = Modifier,
  first: @Composable () -> Unit,
  second: @Composable () -> Unit,
) {
  val spacing = AppTheme.spacing
  if (isWide) {
    Row(
      modifier = modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(spacing.itemGap),
    ) {
      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(spacing.sm),
      ) { first() }
      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(spacing.sm),
      ) { second() }
    }
  } else {
    Column(
      modifier = modifier.fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(spacing.itemGap),
    ) {
      first()
      second()
    }
  }
}
