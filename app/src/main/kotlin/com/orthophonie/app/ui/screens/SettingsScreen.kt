package com.orthophonie.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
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
import com.orthophonie.app.ui.components.AppOutlinedCard
import com.orthophonie.app.ui.components.AppSectionHeader
import com.orthophonie.app.ui.layout.ScreenContentContainer
import com.orthophonie.app.ui.theme.AppTheme

@Composable
fun SettingsScreen(
  modifier: Modifier = Modifier,
  contentPadding: PaddingValues = PaddingValues(),
  devToolsContent: (@Composable () -> Unit)? = null,
) {
  val isWide = AppTheme.layoutType != ScreenLayoutType.COMPACT
  val spacing = AppTheme.spacing

  ScreenContentContainer(
    modifier = modifier,
    contentPadding = contentPadding,
    verticalArrangement = Arrangement.spacedBy(spacing.sectionGap),
  ) {
    AdaptiveTwoPane(
      isWide = isWide,
      first = {
        AppSectionHeader(
          title = stringResource(R.string.settings_accessibility_section),
          modifier = Modifier,
        )
        AppOutlinedCard(
          modifier = Modifier.semantics(mergeDescendants = true) {},
        ) {
          Text(
            text = stringResource(R.string.settings_accessibility_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = stringResource(R.string.settings_accessibility_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      },
      second = {
        AppSectionHeader(
          title = stringResource(R.string.settings_privacy_section),
        )
        AppOutlinedCard(
          modifier = Modifier.semantics(mergeDescendants = true) {},
        ) {
          Text(
            text = stringResource(R.string.settings_privacy_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = stringResource(R.string.settings_privacy_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      },
    )
    devToolsContent?.invoke()
  }
}

@Preview(name = "Phone", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun SettingsScreenPhonePreview() {
  AppTheme(layoutType = ScreenLayoutType.COMPACT) {
    SettingsScreen()
  }
}

@Preview(name = "Tablet", showBackground = true, widthDp = 1280, heightDp = 800)
@Composable
private fun SettingsScreenTabletPreview() {
  AppTheme(layoutType = ScreenLayoutType.EXPANDED) {
    SettingsScreen()
  }
}
