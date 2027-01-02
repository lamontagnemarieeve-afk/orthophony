package com.orthophonie.app.domain.logging

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotContain
import org.junit.Test

class RingBufferLogSinkTest {
  @Test
  fun `Given a full log buffer, When another event arrives, Then the oldest one is evicted`() {
    // Arrange
    var nowMs: Long = 100L
    val logBuffer: RingBufferLogSink =
      RingBufferLogSink(capacity = 3, minLevel = LogLevel.DEBUG, clockMs = { nowMs++ })
    logBuffer.write(LogEvent(LogLevel.DEBUG, "T", "m1"))
    logBuffer.write(LogEvent(LogLevel.INFO, "T", "m2"))
    logBuffer.write(LogEvent(LogLevel.WARN, "T", "m3"))

    // Act
    logBuffer.write(LogEvent(LogLevel.ERROR, "T", "m4"))

    // Assert
    val bufferedEntries: List<BufferedLogEntry> = logBuffer.snapshot()
    bufferedEntries.map { it.message }.shouldContainExactly("m2", "m3", "m4")
    bufferedEntries.map { it.timestampMs }.shouldContainExactly(101L, 102L, 103L)
  }

  @Test
  fun `Given a warn-level buffer, When lower-level events arrive, Then none is kept`() {
    // Arrange
    val logBuffer: RingBufferLogSink = aLogBuffer(minLevel = LogLevel.WARN)

    // Act
    logBuffer.write(LogEvent(LogLevel.VERBOSE, "T", "ignored"))
    logBuffer.write(LogEvent(LogLevel.DEBUG, "T", "ignored"))
    logBuffer.write(LogEvent(LogLevel.INFO, "T", "ignored"))

    // Assert
    logBuffer.snapshot().shouldBeEmpty()
  }

  @Test
  fun `Given an error with private text, When buffered, Then only its type is kept`() {
    // Arrange
    val logBuffer: RingBufferLogSink = aLogBuffer(minLevel = LogLevel.WARN)
    val privateFailure: IllegalArgumentException = IllegalArgumentException("patient-secret-transcript")

    // Act
    logBuffer.write(LogEvent(LogLevel.ERROR, "Audio", "failed", throwable = privateFailure))

    // Assert
    val bufferedEntry: BufferedLogEntry = logBuffer.snapshot().single()
    bufferedEntry shouldBe
      BufferedLogEntry(42L, LogLevel.ERROR, "Audio", "failed", "java.lang.IllegalArgumentException")
    bufferedEntry.toString() shouldNotContain "patient-secret-transcript"
  }

  @Test
  fun `Given an event without a failure, When buffered, Then no failure type is recorded`() {
    // Arrange
    val logBuffer: RingBufferLogSink = aLogBuffer()

    // Act
    logBuffer.write(LogEvent(LogLevel.DEBUG, "T", "first"))

    // Assert
    logBuffer
      .snapshot()
      .single()
      .throwableType
      .shouldBeNull()
  }

  @Test
  fun `Given a buffered event, When the buffer is cleared, Then it is empty`() {
    // Arrange
    val logBuffer: RingBufferLogSink = aLogBuffer()
    logBuffer.write(LogEvent(LogLevel.DEBUG, "T", "first"))

    // Act
    logBuffer.clear()

    // Assert
    logBuffer.snapshot().shouldBeEmpty()
  }

  @Test
  fun `Given a snapshot already taken, When the buffer is cleared, Then the snapshot is unchanged`() {
    // Arrange
    val logBuffer: RingBufferLogSink = aLogBuffer()
    logBuffer.write(LogEvent(LogLevel.DEBUG, "T", "first"))
    val earlierSnapshot: List<BufferedLogEntry> = logBuffer.snapshot()

    // Act
    logBuffer.clear()

    // Assert
    earlierSnapshot.size shouldBe 1
  }

  @Test
  fun `Given a capacity of zero, When the log buffer is created, Then it is rejected`() {
    // Act and Assert
    shouldThrow<IllegalArgumentException> { RingBufferLogSink(capacity = 0) }
  }

  private fun aLogBuffer(minLevel: LogLevel = LogLevel.DEBUG): RingBufferLogSink =
    RingBufferLogSink(capacity = 5, minLevel = minLevel, clockMs = { 42L })
}
