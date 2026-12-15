package com.orthophonie.app.ui.layout

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.orthophonie.app.ui.theme.AppTheme

/**
 * Standard screen body container enforcing coherent horizontal/vertical padding,
 * scaffold inset consumption, and max readable width across phones and tablets.
 */
@Composable
fun ScreenContentContainer(
  modifier: Modifier = Modifier,
  contentPadding: PaddingValues = PaddingValues(),
  scrollable: Boolean = true,
  horizontalAlignment: Alignment.Horizontal = Alignment.Start,
  verticalArrangement: Arrangement.Vertical = Arrangement.spacedBy(AppTheme.spacing.sectionGap),
  content: @Composable ColumnScope.() -> Unit,
) {
  val spacing = AppTheme.spacing
  val scrollModifier = if (scrollable) Modifier.verticalScroll(rememberScrollState()) else Modifier

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .padding(contentPadding)
        .then(scrollModifier),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier =
        Modifier
          .widthIn(max = spacing.maxContentWidth)
          .fillMaxWidth()
          .padding(
            horizontal = spacing.screenHorizontal,
            vertical = spacing.screenVertical,
          ),
      horizontalAlignment = horizontalAlignment,
      verticalArrangement = verticalArrangement,
      content = content,
    )
  }
}
