package com.orthophonie.app.domain.logging

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class PrivacySafeCrashHandlerTest {
  @Test
  fun fromThrowable_omitsAllMessagesAndBoundsCausesAndFrames() {
    val root = IllegalStateException("root-secret-pii")
    val wrapper = RuntimeException("wrapper-secret-pii", root)
    wrapper.addSuppressed(IllegalArgumentException("suppressed-secret-pii"))
    val longStack =
      Array(SanitizedCrashReport.MAX_FRAMES + 10) { idx ->
        StackTraceElement("com.orthophonie.app.Sample", "step$idx", "Sample.kt", idx + 1)
      }
    wrapper.stackTrace = longStack

    val report =
      SanitizedCrashReport.fromThrowable(
        throwable = wrapper,
        threadName = "main\nINJECTED\t" + "x".repeat(80),
        timestampMs = 1_700_000_000_000L,
        appVersion = "1.0.0",
      )
    val text = report.format()

    assertEquals("java.lang.RuntimeException", report.exceptionType)
    assertEquals(listOf("java.lang.IllegalStateException"), report.causeTypes)
    assertEquals(SanitizedCrashReport.MAX_FRAMES, report.stackFrames.size)
    assertEquals(SanitizedCrashReport.MAX_THREAD_NAME_LENGTH, report.threadName.length)
    assertFalse(report.threadName.contains('\n'))
    assertFalse(report.threadName.contains('\t'))
    assertFalse(text.contains("root-secret-pii"))
    assertFalse(text.contains("wrapper-secret-pii"))
    assertFalse(text.contains("suppressed-secret-pii"))
    assertTrue(text.contains("exception=java.lang.RuntimeException"))
    assertTrue(text.contains("causes=java.lang.IllegalStateException"))
    assertTrue(text.contains("at com.orthophonie.app.Sample.step0(Sample.kt:1)"))
  }

  @Test
  fun fromThrowable_handlesCyclicAndDeepCauseChains() {
    val deep = IllegalStateException("d1")
    val c1 = RuntimeException("c1", deep)
    val c2 = RuntimeException("c2", c1)
    val c3 = RuntimeException("c3", c2)
    val c4 = RuntimeException("c4", c3)
    val c5 = RuntimeException("c5", c4)
    val top = RuntimeException("top", c5)

    val report = SanitizedCrashReport.fromThrowable(top, "worker", 10L, "1.0.0")
    assertEquals(SanitizedCrashReport.MAX_CAUSE_DEPTH, report.causeTypes.size)
  }

  @Test
  fun uncaughtException_logsSanitizedSummaryPersistsOnceAndAlwaysDelegates() {
    val recordedReports = mutableListOf<SanitizedCrashReport>()
    val delegated = mutableListOf<Pair<Thread, Throwable>>()
    val loggedEvents = mutableListOf<LogEvent>()
    val logger =
      object : AppLogger {
        override val tag: String = "CrashTest"

        override fun isLoggable(level: LogLevel): Boolean = true

        override fun log(
          level: LogLevel,
          throwable: Throwable?,
          message: String,
        ) {
          loggedEvents += LogEvent(level, tag, message, throwable)
        }
      }
    val handler =
      PrivacySafeCrashHandler(
        previousHandler = { t, e -> delegated += t to e },
        appVersion = "1.0.0",
        onReport = { report ->
          recordedReports += report
          throw IllegalStateException("disk full")
        },
        logger = logger,
        clockMs = { 999L },
      )
    val thread = Thread("audio-worker")
    val firstCrash = IllegalArgumentException("secret-voice-text")
    val secondCrash = IllegalStateException("second-crash")

    handler.uncaughtException(thread, firstCrash)
    handler.uncaughtException(thread, secondCrash)

    assertEquals(1, recordedReports.size)
    assertEquals(999L, recordedReports.single().timestampMs)
    assertEquals(1, loggedEvents.size)
    assertNull(loggedEvents.single().throwable)
    assertFalse(loggedEvents.single().message.contains("secret-voice-text"))
    assertEquals(2, delegated.size)
    assertSame(firstCrash, delegated[0].second)
    assertSame(secondCrash, delegated[1].second)
  }
}
