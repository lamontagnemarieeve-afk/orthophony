package com.orthophonie.app.domain.logging

import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeSameInstanceAs
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import org.junit.After
import org.junit.Test

class AppLogTest {
  @After
  fun tearDown() {
    AppLog.clearSinks()
  }

  @Test
  fun `Given a warn-only sink, When a debug message is logged, Then the message is never built`() {
    // Arrange
    var messageWasBuilt: Boolean = false
    givenInstalledSink(minLevel = LogLevel.WARN)
    val featureLogger: AppLogger = AppLog.logger<AppLogTest>()

    // Act
    featureLogger.d {
      messageWasBuilt = true
      "should not run"
    }

    // Assert
    messageWasBuilt.shouldBeFalse()
  }

  @Test
  fun `Given two sinks, one installed twice, When an event is logged, Then each receives it once`() {
    // Arrange
    val firstSinkEvents: MutableList<LogEvent> = mutableListOf()
    val secondSinkEvents: MutableList<LogEvent> = mutableListOf()
    val firstSink: LogSink = givenInstalledSink(receivedEvents = firstSinkEvents)
    givenInstalledSink(receivedEvents = secondSinkEvents)
    AppLog.install(firstSink)
    val featureLogger: AppLogger = AppLog.logger("FeatureTag")

    // Act
    featureLogger.i { "first event" }

    // Assert
    val firstEvent: LogEvent = LogEvent(LogLevel.INFO, "FeatureTag", "first event")
    firstSinkEvents.shouldContainExactly(firstEvent)
    secondSinkEvents.shouldContainExactly(firstEvent)
  }

  @Test
  fun `Given an uninstalled sink, When an event is logged, Then only the remaining sink receives it`() {
    // Arrange
    val removedSinkEvents: MutableList<LogEvent> = mutableListOf()
    val remainingSinkEvents: MutableList<LogEvent> = mutableListOf()
    val removedSink: LogSink = givenInstalledSink(receivedEvents = removedSinkEvents)
    givenInstalledSink(receivedEvents = remainingSinkEvents)
    AppLog.uninstall(removedSink)
    val featureLogger: AppLogger = AppLog.logger("FeatureTag")

    // Act
    featureLogger.w { "second event" }

    // Assert
    removedSinkEvents.shouldBeEmpty()
    remainingSinkEvents.shouldContainExactly(LogEvent(LogLevel.WARN, "FeatureTag", "second event"))
  }

  @Test
  fun `Given a warn-only sink, When every level below error is logged, Then none of them arrives`() {
    // Arrange
    val warnSinkEvents: MutableList<LogEvent> = mutableListOf()
    givenInstalledSink(minLevel = LogLevel.WARN, receivedEvents = warnSinkEvents)
    val featureLogger: AppLogger = AppLog.logger<AppLogTest>()

    // Act
    featureLogger.v { "ignored" }
    featureLogger.d { "ignored" }
    featureLogger.i { "ignored" }

    // Assert
    warnSinkEvents.shouldBeEmpty()
  }

  @Test
  fun `Given a class logger, When it logs an error, Then the class tag and the failure arrive`() {
    // Arrange
    val warnSinkEvents: MutableList<LogEvent> = mutableListOf()
    givenInstalledSink(minLevel = LogLevel.WARN, receivedEvents = warnSinkEvents)
    val failure: IllegalStateException = IllegalStateException("boom")
    val featureLogger: AppLogger = AppLog.logger<AppLogTest>()

    // Act
    featureLogger.e(failure) { "failed" }

    // Assert
    warnSinkEvents.size shouldBe 1
    val receivedEvent: LogEvent = warnSinkEvents.single()
    receivedEvent.tag shouldBe "AppLogTest"
    receivedEvent.level shouldBe LogLevel.ERROR
    receivedEvent.message shouldBe "failed"
    receivedEvent.throwable shouldBeSameInstanceAs failure
  }

  private fun givenInstalledSink(
    minLevel: LogLevel = LogLevel.VERBOSE,
    receivedEvents: MutableList<LogEvent> = mutableListOf(),
  ): LogSink {
    val installedSink: LogSink =
      mockk {
        every { isLoggable(any()) } answers { firstArg<LogLevel>() >= minLevel }
        justRun { write(capture(receivedEvents)) }
      }
    AppLog.install(installedSink)
    return installedSink
  }
}
