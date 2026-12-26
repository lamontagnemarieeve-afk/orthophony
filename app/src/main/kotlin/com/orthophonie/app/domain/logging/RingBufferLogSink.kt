package com.orthophonie.app.domain.logging

/**
 * Sanitized, immutable snapshot of a [LogEvent] held in memory by [RingBufferLogSink].
 *
 * Only [throwableType] (class name) is retained—never the raw [Throwable] instance or its
 * message—to avoid leaking PII or pinning object graphs in memory.
 */
data class BufferedLogEntry(
  val timestampMs: Long,
  val level: LogLevel,
  val tag: String,
  val message: String,
  val throwableType: String? = null,
)

/**
 * Thread-safe bounded in-memory [LogSink] for local diagnostics.
 *
 * Keeps the most recent [capacity] events at or above [minLevel], evicting the oldest entry
 * when full. Pure Kotlin with zero persistence; entries are cleared on [clear] or process death.
 */
class RingBufferLogSink(
  val capacity: Int = DEFAULT_CAPACITY,
  private val minLevel: LogLevel = LogLevel.DEBUG,
  private val clockMs: () -> Long = { System.currentTimeMillis() },
) : LogSink {
  private val lock = Any()
  private val entries = ArrayDeque<BufferedLogEntry>(capacity)

  init {
    require(capacity > 0) { "RingBufferLogSink capacity must be positive, was $capacity" }
  }

  override fun isLoggable(level: LogLevel): Boolean = level >= minLevel

  override fun write(event: LogEvent) {
    if (!isLoggable(event.level)) return
    val entry =
      BufferedLogEntry(
        timestampMs = clockMs(),
        level = event.level,
        tag = event.tag,
        message = event.message,
        throwableType = event.throwable?.javaClass?.name,
      )
    synchronized(lock) {
      if (entries.size == capacity) {
        entries.removeFirst()
      }
      entries.addLast(entry)
    }
  }

  fun snapshot(): List<BufferedLogEntry> = synchronized(lock) { entries.toList() }

  fun clear() {
    synchronized(lock) {
      entries.clear()
    }
  }

  companion object {
    const val DEFAULT_CAPACITY = 200
  }
}
