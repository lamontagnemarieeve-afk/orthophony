package com.orthophonie.app.ui

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.orthophonie.app.R
import com.orthophonie.app.data.logging.LocalCrashReportStore
import com.orthophonie.app.domain.logging.LogEvent
import com.orthophonie.app.domain.logging.LogLevel
import com.orthophonie.app.domain.logging.RingBufferLogSink
import com.orthophonie.app.domain.logging.SanitizedCrashReport
import com.orthophonie.app.domain.model.EvaluationRecord
import com.orthophonie.app.domain.model.PillarId
import com.orthophonie.app.domain.repository.InMemoryEvaluationRepository
import com.orthophonie.app.ui.devmode.DEV_MODE_LOGS_FULLSCREEN_TAG
import com.orthophonie.app.ui.devmode.DevModeSection
import com.orthophonie.app.ui.theme.AppTheme
import org.junit.After
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.io.File

class DevModeSectionTest {
  @get:Rule
  val composeTestRule = createAndroidComposeRule<ComponentActivity>()

  private lateinit var tempDir: File
  private lateinit var crashStore: LocalCrashReportStore
  private lateinit var logBuffer: RingBufferLogSink
  private lateinit var evaluationRepository: InMemoryEvaluationRepository

  @Before
  fun setUp() {
    tempDir = File(composeTestRule.activity.cacheDir, "dev_mode_test_${System.nanoTime()}").apply { mkdirs() }
    crashStore = LocalCrashReportStore(directoryProvider = { tempDir })
    logBuffer = RingBufferLogSink(capacity = 10, minLevel = LogLevel.DEBUG, clockMs = { 1_000L })
    evaluationRepository = InMemoryEvaluationRepository()
  }

  @After
  fun tearDown() {
    tempDir.deleteRecursively()
  }

  @Test
  fun emptyState_showsPlaceholdersAndDisablesClearButtons() {
    setDevModeContent()

    val activity = composeTestRule.activity
    composeTestRule.onNodeWithText(activity.getString(R.string.dev_mode_crash_empty)).assertIsDisplayed()
    composeTestRule.onNodeWithText(activity.getString(R.string.dev_mode_logs_empty)).assertIsDisplayed()
    composeTestRule
      .onNodeWithContentDescription(activity.getString(R.string.dev_mode_crash_clear_cd))
      .assertIsNotEnabled()
    composeTestRule
      .onNodeWithContentDescription(activity.getString(R.string.dev_mode_logs_open_cd))
      .performScrollTo()
      .assertIsEnabled()
      .performClick()
    composeTestRule.onNodeWithTag(DEV_MODE_LOGS_FULLSCREEN_TAG).assertIsDisplayed()
    composeTestRule
      .onNodeWithContentDescription(activity.getString(R.string.dev_mode_logs_clear_cd))
      .assertIsNotEnabled()
    composeTestRule
      .onNodeWithContentDescription(activity.getString(R.string.dev_mode_logs_close_cd))
      .performClick()
    composeTestRule.onNodeWithTag(DEV_MODE_LOGS_FULLSCREEN_TAG).assertDoesNotExist()
    composeTestRule
      .onNodeWithText(activity.getString(R.string.dev_mode_eval_empty))
      .performScrollTo()
      .assertIsDisplayed()
    composeTestRule
      .onNodeWithContentDescription(activity.getString(R.string.dev_mode_eval_reset_cd))
      .performScrollTo()
      .assertIsNotEnabled()
  }

  @Test
  fun populatedState_supportsRefreshingAndClearingCrashReportAndLogs() {
    val report =
      SanitizedCrashReport(
        timestampMs = 1_000L,
        appVersion = "1.0.0",
        threadName = "main",
        exceptionType = "java.lang.IllegalStateException",
        causeTypes = emptyList(),
        stackFrames = listOf("com.orthophonie.app.Demo.run(Demo.kt:42)"),
      )
    crashStore.save(report)
    logBuffer.write(LogEvent(level = LogLevel.INFO, tag = "DemoTag", message = "first event"))
    evaluationRepository =
      InMemoryEvaluationRepository(
        initialRecords =
          listOf(
            EvaluationRecord(PillarId.LEXICON, firstTrySuccess = true, timestampMs = 1_000L),
            EvaluationRecord(PillarId.MORPHOSYNTAX, firstTrySuccess = false, timestampMs = 2_000L),
          ),
      )

    setDevModeContent()

    val activity = composeTestRule.activity
    composeTestRule.waitUntil(timeoutMillis = 5_000) {
      composeTestRule
        .onAllNodes(hasText("exception=java.lang.IllegalStateException", substring = true))
        .fetchSemanticsNodes()
        .isNotEmpty()
    }
    composeTestRule.onNodeWithText("exception=java.lang.IllegalStateException", substring = true).assertIsDisplayed()

    composeTestRule
      .onNodeWithContentDescription(activity.getString(R.string.dev_mode_logs_open_cd))
      .performScrollTo()
      .performClick()
    composeTestRule.onNodeWithTag(DEV_MODE_LOGS_FULLSCREEN_TAG).assertIsDisplayed()
    composeTestRule.onNodeWithText("I/DemoTag: first event", substring = true).assertIsDisplayed()

    logBuffer.write(LogEvent(level = LogLevel.WARN, tag = "DemoTag", message = "second event"))
    composeTestRule
      .onNodeWithContentDescription(activity.getString(R.string.dev_mode_logs_refresh_cd))
      .performClick()
    composeTestRule.onNodeWithText("W/DemoTag: second event", substring = true).assertIsDisplayed()

    composeTestRule
      .onNodeWithContentDescription(activity.getString(R.string.dev_mode_logs_clear_cd))
      .assertIsEnabled()
      .performClick()
    assertTrue(logBuffer.snapshot().isEmpty())
    composeTestRule.onNodeWithText(activity.getString(R.string.dev_mode_logs_empty)).assertIsDisplayed()

    composeTestRule
      .onNodeWithContentDescription(activity.getString(R.string.dev_mode_logs_close_cd))
      .performClick()
    composeTestRule.onNodeWithTag(DEV_MODE_LOGS_FULLSCREEN_TAG).assertDoesNotExist()

    composeTestRule
      .onNodeWithContentDescription(activity.getString(R.string.dev_mode_crash_clear_cd))
      .performScrollTo()
      .assertIsEnabled()
      .performClick()
    composeTestRule.waitUntil(timeoutMillis = 5_000) { crashStore.readLatest() == null }
    assertNull(crashStore.readLatest())
    composeTestRule
      .onNodeWithText(activity.getString(R.string.dev_mode_crash_empty))
      .performScrollTo()
      .assertIsDisplayed()

    composeTestRule
      .onNodeWithText(activity.getString(R.string.dev_mode_eval_count, 2))
      .performScrollTo()
      .assertIsDisplayed()
    composeTestRule
      .onNodeWithContentDescription(activity.getString(R.string.dev_mode_eval_reset_cd))
      .performScrollTo()
      .assertIsEnabled()
      .performClick()
    composeTestRule.waitUntil(timeoutMillis = 5_000) { evaluationRepository.records.value.isEmpty() }
    assertTrue(evaluationRepository.records.value.isEmpty())
    composeTestRule
      .onNodeWithText(activity.getString(R.string.dev_mode_eval_empty))
      .performScrollTo()
      .assertIsDisplayed()
  }

  private fun setDevModeContent() {
    composeTestRule.setContent {
      AppTheme(layoutType = ScreenLayoutType.COMPACT) {
        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
          DevModeSection(
            logBuffer = logBuffer,
            crashReportStore = crashStore,
            evaluationRepository = evaluationRepository,
          )
        }
      }
    }
  }
}
