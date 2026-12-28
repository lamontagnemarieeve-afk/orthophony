package com.orthophonie.app.ui.devmode

import androidx.compose.runtime.Composable
import com.orthophonie.app.OrthophonApplication

/**
 * Provides the developer diagnostics section in non-release builds only.
 */
fun rememberDevModeContent(application: OrthophonApplication): (@Composable () -> Unit)? =
  {
    DevModeSection(
      logBuffer = application.debugLogBuffer,
      crashReportStore = application.crashReportStore,
      evaluationRepository = application.appContainer.evaluationRepository,
    )
  }
