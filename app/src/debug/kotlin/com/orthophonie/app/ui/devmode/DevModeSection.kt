package com.orthophonie.app.ui.devmode

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.orthophonie.app.R
import com.orthophonie.app.data.logging.LocalCrashReportStore
import com.orthophonie.app.domain.logging.BufferedLogEntry
import com.orthophonie.app.domain.logging.LogLevel
import com.orthophonie.app.domain.logging.RingBufferLogSink
import com.orthophonie.app.ui.ScreenLayoutType
import com.orthophonie.app.ui.components.AdaptiveTwoPane
import com.orthophonie.app.ui.components.AppCategoryChip
import com.orthophonie.app.ui.components.AppOutlinedCard
import com.orthophonie.app.ui.components.AppSectionHeader
import com.orthophonie.app.ui.theme.AppTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

internal const val DEV_MODE_SECTION_TAG = "dev_mode_section"
internal const val DEV_MODE_CRASH_REPORT_TAG = "dev_mode_crash_report"
internal const val DEV_MODE_LOGS_TAG = "dev_mode_logs"

private val LogViewportMaxHeight = 360.dp
private const val LOG_TIME_PATTERN = "HH:mm:ss.SSS"

/**
 * Debug-only diagnostics panel displaying the latest sanitized crash report and in-memory log buffer.
 *
 * Crash report disk I/O runs on [Dispatchers.IO] to keep startup and UI threads StrictMode-clean.
 */
@Composable
fun DevModeSection(
  logBuffer: RingBufferLogSink?,
  crashReportStore: LocalCrashReportStore,
  modifier: Modifier = Modifier,
) {
  val isWide = AppTheme.layoutType != ScreenLayoutType.COMPACT
  val scope = rememberCoroutineScope()
  var crashRefreshVersion by remember { mutableIntStateOf(0) }
  var logsRefreshVersion by remember { mutableIntStateOf(0) }
  var crashReport by remember { mutableStateOf<String?>(null) }

  LaunchedEffect(crashReportStore, crashRefreshVersion) {
    crashReport = withContext(Dispatchers.IO) { crashReportStore.readLatest() }
  }

  val logs =
    remember(logBuffer, logsRefreshVersion) {
      logBuffer?.snapshot().orEmpty().asReversed()
    }
  val formattedLogs = remember(logs) { formatBufferedLogs(logs) }

  AppSectionHeader(
    title = stringResource(R.string.dev_mode_section_title),
    subtitle = stringResource(R.string.dev_mode_section_subtitle),
    modifier = modifier.testTag(DEV_MODE_SECTION_TAG),
  )
  AppCategoryChip(
    label = stringResource(R.string.dev_mode_badge),
    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
    contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
  )

  AdaptiveTwoPane(
    isWide = isWide,
    first = {
      CrashReportCard(
        crashReport = crashReport,
        onRefresh = { crashRefreshVersion++ },
        onClear = {
          scope.launch {
            withContext(Dispatchers.IO) { crashReportStore.clear() }
            crashRefreshVersion++
          }
        },
      )
    },
    second = {
      LogBufferCard(
        isBufferAvailable = logBuffer != null,
        logCount = logs.size,
        capacity = logBuffer?.capacity ?: 0,
        formattedLogs = formattedLogs,
        onRefresh = { logsRefreshVersion++ },
        onClear = {
          logBuffer?.clear()
          logsRefreshVersion++
        },
      )
    },
  )
}

@Composable
private fun CrashReportCard(
  crashReport: String?,
  onRefresh: () -> Unit,
  onClear: () -> Unit,
) {
  val spacing = AppTheme.spacing
  AppOutlinedCard(modifier = Modifier.testTag(DEV_MODE_CRASH_REPORT_TAG)) {
    Text(
      text = stringResource(R.string.dev_mode_crash_title),
      style = MaterialTheme.typography.titleMedium,
      color = MaterialTheme.colorScheme.onSurface,
    )
    DiagnosticActionRow(
      refreshLabel = stringResource(R.string.dev_mode_crash_refresh),
      refreshContentDescription = stringResource(R.string.dev_mode_crash_refresh_cd),
      clearLabel = stringResource(R.string.dev_mode_crash_clear),
      clearContentDescription = stringResource(R.string.dev_mode_crash_clear_cd),
      clearEnabled = crashReport != null,
      onRefresh = onRefresh,
      onClear = onClear,
    )
    if (crashReport == null) {
      Text(
        text = stringResource(R.string.dev_mode_crash_empty),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    } else {
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
      ) {
        SelectionContainer {
          Box(
            modifier =
              Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(spacing.sm),
          ) {
            Text(
              text = crashReport.trimEnd(),
              style = MaterialTheme.typography.bodySmall,
              fontFamily = FontFamily.Monospace,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun LogBufferCard(
  isBufferAvailable: Boolean,
  logCount: Int,
  capacity: Int,
  formattedLogs: String,
  onRefresh: () -> Unit,
  onClear: () -> Unit,
) {
  val spacing = AppTheme.spacing
  AppOutlinedCard(modifier = Modifier.testTag(DEV_MODE_LOGS_TAG)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = stringResource(R.string.dev_mode_logs_title),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.weight(1f),
      )
      if (isBufferAvailable) {
        AppCategoryChip(
          label = stringResource(R.string.dev_mode_logs_count, logCount, capacity),
        )
      }
    }
    DiagnosticActionRow(
      refreshLabel = stringResource(R.string.dev_mode_logs_refresh),
      refreshContentDescription = stringResource(R.string.dev_mode_logs_refresh_cd),
      clearLabel = stringResource(R.string.dev_mode_logs_clear),
      clearContentDescription = stringResource(R.string.dev_mode_logs_clear_cd),
      clearEnabled = isBufferAvailable && logCount > 0,
      onRefresh = onRefresh,
      onClear = onClear,
    )
    when {
      !isBufferAvailable -> {
        Text(
          text = stringResource(R.string.dev_mode_logs_unavailable),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      logCount == 0 -> {
        Text(
          text = stringResource(R.string.dev_mode_logs_empty),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      else -> {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = MaterialTheme.shapes.medium,
          color = MaterialTheme.colorScheme.surfaceContainerLow,
        ) {
          SelectionContainer {
            Box(
              modifier =
                Modifier
                  .fillMaxWidth()
                  .heightIn(max = LogViewportMaxHeight)
                  .verticalScroll(rememberScrollState())
                  .horizontalScroll(rememberScrollState())
                  .padding(spacing.sm),
            ) {
              Text(
                text = formattedLogs,
                style = MaterialTheme.typography.bodySmall,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun DiagnosticActionRow(
  refreshLabel: String,
  refreshContentDescription: String,
  clearLabel: String,
  clearContentDescription: String,
  clearEnabled: Boolean,
  onRefresh: () -> Unit,
  onClear: () -> Unit,
) {
  val spacing = AppTheme.spacing
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(spacing.sm),
  ) {
    OutlinedButton(
      onClick = onRefresh,
      modifier =
        Modifier
          .weight(1f)
          .heightIn(min = spacing.minTouchTarget)
          .semantics { contentDescription = refreshContentDescription },
      shape = MaterialTheme.shapes.medium,
    ) {
      Text(text = refreshLabel, style = MaterialTheme.typography.labelLarge)
    }
    OutlinedButton(
      onClick = onClear,
      enabled = clearEnabled,
      modifier =
        Modifier
          .weight(1f)
          .heightIn(min = spacing.minTouchTarget)
          .semantics { contentDescription = clearContentDescription },
      shape = MaterialTheme.shapes.medium,
    ) {
      Text(text = clearLabel, style = MaterialTheme.typography.labelLarge)
    }
  }
}

internal fun formatBufferedLogs(
  entries: List<BufferedLogEntry>,
  timeZone: TimeZone = TimeZone.getDefault(),
): String {
  if (entries.isEmpty()) return ""
  val timeFormat = SimpleDateFormat(LOG_TIME_PATTERN, Locale.ROOT).apply { this.timeZone = timeZone }
  return entries.joinToString(separator = "\n") { entry ->
    val time = timeFormat.format(Date(entry.timestampMs))
    val level = entry.level.toShortCode()
    val throwableSuffix = entry.throwableType?.let { " [$it]" }.orEmpty()
    "$time $level/${entry.tag}: ${entry.message}$throwableSuffix"
  }
}

private fun LogLevel.toShortCode(): Char =
  when (this) {
    LogLevel.VERBOSE -> 'V'
    LogLevel.DEBUG -> 'D'
    LogLevel.INFO -> 'I'
    LogLevel.WARN -> 'W'
    LogLevel.ERROR -> 'E'
  }
