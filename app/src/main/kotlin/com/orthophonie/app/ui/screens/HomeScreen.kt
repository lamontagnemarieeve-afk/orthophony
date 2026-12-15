package com.orthophonie.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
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
import com.orthophonie.app.ui.components.AdaptiveTwoPane
import com.orthophonie.app.ui.components.AppElevatedCard
import com.orthophonie.app.ui.components.AppOutlinedCard
import com.orthophonie.app.ui.components.AppPrimaryButton
import com.orthophonie.app.ui.components.AppSectionHeader
import com.orthophonie.app.ui.layout.ScreenContentContainer
import com.orthophonie.app.ui.theme.AppTheme

@Composable
fun HomeScreen(
  onNavigateToExercises: () -> Unit,
  modifier: Modifier = Modifier,
  contentPadding: PaddingValues = PaddingValues(),
) {
  val appName = stringResource(R.string.app_name)
  val isWide = AppTheme.layoutType != ScreenLayoutType.COMPACT
  val spacing = AppTheme.spacing

  ScreenContentContainer(
    modifier = modifier,
    contentPadding = contentPadding,
    verticalArrangement = Arrangement.spacedBy(spacing.sectionGap),
  ) {
    AppElevatedCard(
      containerColor = MaterialTheme.colorScheme.primaryContainer,
    ) {
      Text(
        text = stringResource(R.string.home_greeting, appName),
        style = if (isWide) MaterialTheme.typography.headlineLarge else MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onPrimaryContainer,
      )
      Text(
        text = stringResource(R.string.home_subtitle),
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onPrimaryContainer,
      )
      AppPrimaryButton(
        text = stringResource(R.string.home_cta_exercises),
        onClick = onNavigateToExercises,
        modifier = if (isWide) Modifier else Modifier.fillMaxWidth(),
      )
    }

    AppSectionHeader(
      title = stringResource(R.string.home_overview_section),
    )

    AdaptiveTwoPane(
      isWide = isWide,
      first = {
        AppOutlinedCard(
          modifier = Modifier.semantics(mergeDescendants = true) {},
        ) {
          Text(
            text = stringResource(R.string.home_card_adaptive_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = stringResource(R.string.home_card_adaptive_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      },
      second = {
        AppOutlinedCard(
          modifier = Modifier.semantics(mergeDescendants = true) {},
        ) {
          Text(
            text = stringResource(R.string.home_card_privacy_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = stringResource(R.string.home_card_privacy_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      },
    )
  }
}

@Preview(name = "Phone", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun HomeScreenPhonePreview() {
  AppTheme(layoutType = ScreenLayoutType.COMPACT) {
    HomeScreen(onNavigateToExercises = {})
  }
}

@Preview(name = "Tablet", showBackground = true, widthDp = 1280, heightDp = 800)
@Composable
private fun HomeScreenTabletPreview() {
  AppTheme(layoutType = ScreenLayoutType.EXPANDED) {
    HomeScreen(onNavigateToExercises = {})
  }
}
