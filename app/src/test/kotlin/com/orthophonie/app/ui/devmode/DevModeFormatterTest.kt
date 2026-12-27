package com.orthophonie.app.ui.devmode

import com.orthophonie.app.domain.logging.BufferedLogEntry
import com.orthophonie.app.domain.logging.LogLevel
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.TimeZone

class DevModeFormatterTest {
  @Test
  fun formatBufferedLogs_returnsEmptyStringWhenListIsEmpty() {
    assertEquals("", formatBufferedLogs(emptyList(), TimeZone.getTimeZone("UTC")))
  }

  @Test
  fun formatBufferedLogs_formatsLevelsTimestampTagMessageAndThrowableType() {
    val entries =
      listOf(
        BufferedLogEntry(timestampMs = 0L, level = LogLevel.VERBOSE, tag = "T1", message = "v"),
        BufferedLogEntry(timestampMs = 1_234L, level = LogLevel.DEBUG, tag = "T2", message = "d"),
        BufferedLogEntry(timestampMs = 62_005L, level = LogLevel.INFO, tag = "T3", message = "i"),
        BufferedLogEntry(timestampMs = 3_600_000L, level = LogLevel.WARN, tag = "T4", message = "w"),
        BufferedLogEntry(
          timestampMs = 3_661_009L,
          level = LogLevel.ERROR,
          tag = "Crash",
          message = "failed",
          throwableType = "java.lang.IllegalStateException",
        ),
      )

    val formatted = formatBufferedLogs(entries, TimeZone.getTimeZone("UTC"))

    assertEquals(
      """
      00:00:00.000 V/T1: v
      00:00:01.234 D/T2: d
      00:01:02.005 I/T3: i
      01:00:00.000 W/T4: w
      01:01:01.009 E/Crash: failed [java.lang.IllegalStateException]
      """.trimIndent(),
      formatted,
    )
  }
}
