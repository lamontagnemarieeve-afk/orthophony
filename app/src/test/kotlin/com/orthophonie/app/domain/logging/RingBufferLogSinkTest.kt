package com.orthophonie.app.domain.logging

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RingBufferLogSinkTest {
  @Test
  fun write_evictsOldestEntryWhenCapacityExceeded() {
    var now = 100L
    val sink = RingBufferLogSink(capacity = 3, minLevel = LogLevel.DEBUG, clockMs = { now++ })

    sink.write(LogEvent(LogLevel.DEBUG, "T", "m1"))
    sink.write(LogEvent(LogLevel.INFO, "T", "m2"))
    sink.write(LogEvent(LogLevel.WARN, "T", "m3"))
    sink.write(LogEvent(LogLevel.ERROR, "T", "m4"))

    val entries = sink.snapshot()
    assertEquals(listOf("m2", "m3", "m4"), entries.map { it.message })
    assertEquals(listOf(101L, 102L, 103L), entries.map { it.timestampMs })
  }

  @Test
  fun write_filtersByMinLevelAndDropsThrowableMessage() {
    val sink = RingBufferLogSink(capacity = 5, minLevel = LogLevel.WARN, clockMs = { 42L })
    val secret = IllegalArgumentException("patient-secret-transcript")

    sink.write(LogEvent(LogLevel.VERBOSE, "T", "ignored"))
    sink.write(LogEvent(LogLevel.DEBUG, "T", "ignored"))
    sink.write(LogEvent(LogLevel.INFO, "T", "ignored"))
    sink.write(LogEvent(LogLevel.ERROR, "Audio", "failed", throwable = secret))

    val entry = sink.snapshot().single()
    assertEquals(42L, entry.timestampMs)
    assertEquals(LogLevel.ERROR, entry.level)
    assertEquals("Audio", entry.tag)
    assertEquals("java.lang.IllegalArgumentException", entry.throwableType)
    assertFalse(entry.toString().contains("patient-secret-transcript"))
  }

  @Test
  fun clear_emptiesBufferAndSnapshotIsDetached() {
    val sink = RingBufferLogSink(capacity = 2, minLevel = LogLevel.DEBUG, clockMs = { 1L })
    sink.write(LogEvent(LogLevel.DEBUG, "T", "first"))
    val before = sink.snapshot()

    sink.clear()

    assertTrue(sink.snapshot().isEmpty())
    assertEquals(1, before.size)
    assertNull(before.single().throwableType)
  }

  @Test(expected = IllegalArgumentException::class)
  fun constructor_rejectsNonPositiveCapacity() {
    RingBufferLogSink(capacity = 0)
  }
}
