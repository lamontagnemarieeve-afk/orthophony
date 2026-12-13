package com.orthophonie.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.orthophonie.app.R
import com.orthophonie.app.ui.theme.AppTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HelloWorldScreen(modifier: Modifier = Modifier) {
  val appName = stringResource(R.string.app_name)

  Scaffold(
    modifier = modifier.fillMaxSize(),
    topBar = {
      CenterAlignedTopAppBar(
        title = { Text(text = appName) },
        colors =
          TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
          ),
      )
    },
  ) { innerPadding ->
    BoxWithConstraints(
      modifier =
        Modifier
          .fillMaxSize()
          .padding(innerPadding),
    ) {
      val layoutType = layoutTypeForWidth(maxWidth)
      when (layoutType) {
        ScreenLayoutType.COMPACT -> PhoneHelloWorldContent(appName = appName)
        ScreenLayoutType.MEDIUM,
        ScreenLayoutType.EXPANDED ->
          TabletHelloWorldContent(
            appName = appName,
            isExpanded = layoutType == ScreenLayoutType.EXPANDED,
          )
      }
    }
  }
}

@Composable
private fun PhoneHelloWorldContent(
  appName: String,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier =
      modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 24.dp, vertical = 32.dp),
    contentAlignment = Alignment.Center,
  ) {
    HeroGreetingCard(
      appName = appName,
      isWide = false,
      modifier = Modifier.fillMaxWidth(),
    )
  }
}

@Composable
private fun TabletHelloWorldContent(
  appName: String,
  isExpanded: Boolean,
  modifier: Modifier = Modifier,
) {
  val horizontalPadding = if (isExpanded) 48.dp else 32.dp

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = horizontalPadding, vertical = 40.dp),
    contentAlignment = Alignment.Center,
  ) {
    Row(
      modifier =
        Modifier
          .widthIn(max = 920.dp)
          .fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(24.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      HeroGreetingCard(
        appName = appName,
        isWide = true,
        modifier = Modifier.weight(1.2f),
      )
      AdaptiveInfoCard(
        modifier = Modifier.weight(1f),
      )
    }
  }
}

@Composable
private fun HeroGreetingCard(
  appName: String,
  isWide: Boolean,
  modifier: Modifier = Modifier,
) {
  ElevatedCard(
    modifier = modifier,
    colors =
      CardDefaults.elevatedCardColors(
        containerColor = MaterialTheme.colorScheme.surface,
      ),
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .padding(horizontal = 28.dp, vertical = if (isWide) 40.dp else 32.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = stringResource(R.string.hello_world),
        style = if (isWide) MaterialTheme.typography.headlineLarge else MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.primary,
        textAlign = TextAlign.Center,
      )
      Text(
        text = stringResource(R.string.welcome_message, appName),
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )
    }
  }
}

@Composable
private fun AdaptiveInfoCard(modifier: Modifier = Modifier) {
  OutlinedCard(modifier = modifier) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .padding(28.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text(
        text = stringResource(R.string.tablet_panel_title),
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = stringResource(R.string.tablet_panel_body),
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Preview(name = "Phone", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun HelloWorldPhonePreview() {
  AppTheme {
    HelloWorldScreen()
  }
}

@Preview(name = "Tablet", showBackground = true, widthDp = 1280, heightDp = 800)
@Composable
private fun HelloWorldTabletPreview() {
  AppTheme {
    HelloWorldScreen()
  }
}
