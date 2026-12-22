package com.orthophonie.app.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DrawerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailDefaults
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.PermanentDrawerSheet
import androidx.compose.material3.PermanentNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.orthophonie.app.R
import com.orthophonie.app.ui.LocalScreenLayoutType
import com.orthophonie.app.ui.ScreenLayoutType
import com.orthophonie.app.ui.layoutTypeForWidth
import com.orthophonie.app.ui.theme.AppTheme
import com.orthophonie.app.ui.theme.LocalAppSpacing
import com.orthophonie.app.ui.theme.appSpacingFor

internal const val NAV_BAR_TEST_TAG = "adaptive_nav_bar"
internal const val NAV_RAIL_TEST_TAG = "adaptive_nav_rail"
internal const val NAV_DRAWER_TEST_TAG = "adaptive_nav_drawer"

private val CompactHeightThreshold = 480.dp
private val DrawerWidth = 248.dp

/**
 * Top-level Material 3 adaptive navigation shell switching between:
 * - [NavigationBar] on compact screens (`< 600dp`)
 * - [NavigationRail] on medium screens (`600dp..839dp`) or short landscape windows
 * - [PermanentNavigationDrawer] on expanded tablet screens (`>= 840dp`)
 *
 * Also supplies breakpoint-aware [AppTheme.spacing] to all descendant screens.
 */
@Composable
fun AppNavigationShell(
  navigator: AppNavigator,
  modifier: Modifier = Modifier,
  content: @Composable (AppDestination, PaddingValues) -> Unit,
) {
  BackHandler(enabled = navigator.canNavigateBack) {
    navigator.navigateBack()
  }

  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val layoutType = layoutTypeForWidth(maxWidth)
    val useRailInsteadOfDrawer = maxHeight < CompactHeightThreshold
    val spacing = appSpacingFor(layoutType)

    CompositionLocalProvider(
      LocalAppSpacing provides spacing,
      LocalScreenLayoutType provides layoutType,
    ) {
      when {
        layoutType == ScreenLayoutType.COMPACT -> {
          CompactNavigationLayout(
            currentDestination = navigator.currentDestination,
            onSelectDestination = navigator::navigateTo,
            content = content,
          )
        }

        layoutType == ScreenLayoutType.MEDIUM || useRailInsteadOfDrawer -> {
          RailNavigationLayout(
            currentDestination = navigator.currentDestination,
            onSelectDestination = navigator::navigateTo,
            content = content,
          )
        }

        else -> {
          DrawerNavigationLayout(
            currentDestination = navigator.currentDestination,
            onSelectDestination = navigator::navigateTo,
            content = content,
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CompactNavigationLayout(
  currentDestination: AppDestination,
  onSelectDestination: (AppDestination) -> Unit,
  content: @Composable (AppDestination, PaddingValues) -> Unit,
) {
  Scaffold(
    modifier = Modifier.fillMaxSize(),
    contentWindowInsets = WindowInsets.safeDrawing,
    topBar = {
      CenterAlignedTopAppBar(
        title = {
          Text(
            text = stringResource(currentDestination.titleRes),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        },
        colors =
          TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
          ),
      )
    },
    bottomBar = {
      NavigationBar(
        modifier = Modifier.testTag(NAV_BAR_TEST_TAG),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
      ) {
        AppDestination.entries.forEach { destination ->
          val selected = destination == currentDestination
          val cd = stringResource(destination.contentDescriptionRes)
          NavigationBarItem(
            selected = selected,
            onClick = { onSelectDestination(destination) },
            modifier = Modifier.semantics { contentDescription = cd },
            icon = {
              Icon(
                painter = painterResource(destination.iconRes),
                contentDescription = null,
              )
            },
            label = {
              Text(
                text = stringResource(destination.labelRes),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            },
          )
        }
      }
    },
  ) { innerPadding ->
    DestinationContentHost(
      destination = currentDestination,
      contentPadding = innerPadding,
      content = content,
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RailNavigationLayout(
  currentDestination: AppDestination,
  onSelectDestination: (AppDestination) -> Unit,
  content: @Composable (AppDestination, PaddingValues) -> Unit,
) {
  val spacing = AppTheme.spacing
  Row(modifier = Modifier.fillMaxSize()) {
    NavigationRail(
      modifier =
        Modifier
          .fillMaxHeight()
          .testTag(NAV_RAIL_TEST_TAG),
      containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
      windowInsets = NavigationRailDefaults.windowInsets,
    ) {
      Spacer(modifier = Modifier.height(spacing.md))
      AppDestination.entries.forEach { destination ->
        val selected = destination == currentDestination
        val cd = stringResource(destination.contentDescriptionRes)
        NavigationRailItem(
          selected = selected,
          onClick = { onSelectDestination(destination) },
          modifier =
            Modifier
              .padding(vertical = spacing.xxs)
              .semantics { contentDescription = cd },
          icon = {
            Icon(
              painter = painterResource(destination.iconRes),
              contentDescription = null,
            )
          },
          label = {
            Text(
              text = stringResource(destination.labelRes),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          },
        )
      }
    }

    WideNavigationScaffold(
      currentDestination = currentDestination,
      modifier = Modifier.weight(1f).fillMaxHeight(),
      content = content,
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DrawerNavigationLayout(
  currentDestination: AppDestination,
  onSelectDestination: (AppDestination) -> Unit,
  content: @Composable (AppDestination, PaddingValues) -> Unit,
) {
  val spacing = AppTheme.spacing
  PermanentNavigationDrawer(
    modifier = Modifier.fillMaxSize(),
    drawerContent = {
      PermanentDrawerSheet(
        modifier =
          Modifier
            .width(DrawerWidth)
            .testTag(NAV_DRAWER_TEST_TAG),
        drawerContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        windowInsets = DrawerDefaults.windowInsets,
      ) {
        Column(
          modifier =
            Modifier
              .fillMaxHeight()
              .verticalScroll(rememberScrollState())
              .padding(horizontal = spacing.sm, vertical = spacing.lg),
          verticalArrangement = Arrangement.spacedBy(spacing.xs),
        ) {
          Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = spacing.md, vertical = spacing.sm),
          )
          AppDestination.entries.forEach { destination ->
            val selected = destination == currentDestination
            val cd = stringResource(destination.contentDescriptionRes)
            NavigationDrawerItem(
              selected = selected,
              onClick = { onSelectDestination(destination) },
              modifier =
                Modifier
                  .heightIn(min = spacing.minTouchTarget)
                  .semantics { contentDescription = cd },
              icon = {
                Icon(
                  painter = painterResource(destination.iconRes),
                  contentDescription = null,
                )
              },
              label = {
                Text(
                  text = stringResource(destination.labelRes),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              },
              colors =
                NavigationDrawerItemDefaults.colors(
                  selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                  selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                  selectedTextColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
            )
          }
        }
      }
    },
  ) {
    WideNavigationScaffold(
      currentDestination = currentDestination,
      modifier = Modifier.fillMaxSize(),
      content = content,
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WideNavigationScaffold(
  currentDestination: AppDestination,
  modifier: Modifier = Modifier,
  content: @Composable (AppDestination, PaddingValues) -> Unit,
) {
  Scaffold(
    modifier = modifier,
    contentWindowInsets =
      WindowInsets.safeDrawing.only(
        WindowInsetsSides.Top + WindowInsetsSides.End + WindowInsetsSides.Bottom,
      ),
    topBar = {
      TopAppBar(
        title = {
          Text(
            text = stringResource(currentDestination.titleRes),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        },
        colors =
          TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
          ),
      )
    },
  ) { innerPadding ->
    DestinationContentHost(
      destination = currentDestination,
      contentPadding = innerPadding,
      content = content,
    )
  }
}

@Composable
private fun DestinationContentHost(
  destination: AppDestination,
  contentPadding: PaddingValues,
  content: @Composable (AppDestination, PaddingValues) -> Unit,
) {
  Crossfade(
    targetState = destination,
    label = "destination_crossfade",
  ) { targetDestination ->
    content(targetDestination, contentPadding)
  }
}
