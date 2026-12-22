package com.orthophonie.app.domain.logging

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class AppLogTest {
  @After
  fun tearDown() {
    AppLog.clearSinks()
  }

  @Test
  fun lazyMessage_isNotEvaluatedWhenNoSinkAcceptsLevel() {
    var evaluated = false
    val warnOnlySink =
      object : LogSink {
        override fun isLoggable(level: LogLevel): Boolean = level >= LogLevel.WARN

        override fun write(event: LogEvent) = Unit
      }
    AppLog.install(warnOnlySink)

    val log = AppLog.logger<AppLogTest>()
    log.d {
      evaluated = true
      "should not run"
    }

    assertFalse(evaluated)
  }

  @Test
  fun install_dispatchesToMultipleSinksAndUninstallStopsDelivery() {
    val first = RecordingSink()
    val second = RecordingSink()
    AppLog.install(first)
    AppLog.install(second)
    // Duplicate install must not double-log.
    AppLog.install(first)

    val log = AppLog.logger("FeatureTag")
    log.i { "first event" }

    AppLog.uninstall(first)
    log.w { "second event" }

    assertEquals(1, first.events.size)
    assertEquals(2, second.events.size)
    assertEquals("FeatureTag", first.events.single().tag)
    assertEquals(LogLevel.INFO, first.events.single().level)
    assertEquals("first event", first.events.single().message)
    assertEquals(LogLevel.WARN, second.events.last().level)
    assertEquals("second event", second.events.last().message)
  }

  @Test
  fun logger_propagatesReifiedTagAndThrowableAndFiltersBySinkLevel() {
    val warnSink = RecordingSink(minLevel = LogLevel.WARN)
    AppLog.install(warnSink)
    val failure = IllegalStateException("boom")

    val log = AppLog.logger<AppLogTest>()
    log.v { "ignored" }
    log.d { "ignored" }
    log.i { "ignored" }
    log.e(failure) { "failed" }

    assertTrue(warnSink.events.size == 1)
    val event = warnSink.events.single()
    assertEquals("AppLogTest", event.tag)
    assertEquals(LogLevel.ERROR, event.level)
    assertEquals("failed", event.message)
    assertSame(failure, event.throwable)
  }

  private class RecordingSink(
    private val minLevel: LogLevel = LogLevel.VERBOSE,
  ) : LogSink {
    val events = mutableListOf<LogEvent>()

    override fun isLoggable(level: LogLevel): Boolean = level >= minLevel

    override fun write(event: LogEvent) {
      events += event
    }
  }
}
