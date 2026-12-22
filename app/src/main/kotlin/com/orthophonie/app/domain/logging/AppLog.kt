package com.orthophonie.app.domain.logging

/**
 * Severity levels ordered from most verbose to most severe.
 */
enum class LogLevel {
  VERBOSE,
  DEBUG,
  INFO,
  WARN,
  ERROR,
}

/**
 * Immutable log payload passed to registered [LogSink]s.
 *
 * Privacy contract: never place patient/child PII, raw audio, or speech transcripts
 * in [message] or [throwable].
 */
data class LogEvent(
  val level: LogLevel,
  val tag: String,
  val message: String,
  val throwable: Throwable? = null,
)

/**
 * Open/Closed extension point for log destinations (Logcat, ring buffer, encrypted file, etc.).
 * New destinations implement this interface and register via [AppLog.install] without modifying callers.
 */
fun interface LogSink {
  fun isLoggable(level: LogLevel): Boolean = true

  fun write(event: LogEvent)
}

/**
 * Feature-scoped logger contract independent of Android framework classes.
 */
interface AppLogger {
  val tag: String

  fun isLoggable(level: LogLevel): Boolean

  fun log(
    level: LogLevel,
    throwable: Throwable? = null,
    message: String,
  )
}

inline fun AppLogger.v(
  throwable: Throwable? = null,
  message: () -> String,
) {
  if (isLoggable(LogLevel.VERBOSE)) {
    log(LogLevel.VERBOSE, throwable, message())
  }
}

inline fun AppLogger.d(
  throwable: Throwable? = null,
  message: () -> String,
) {
  if (isLoggable(LogLevel.DEBUG)) {
    log(LogLevel.DEBUG, throwable, message())
  }
}

inline fun AppLogger.i(
  throwable: Throwable? = null,
  message: () -> String,
) {
  if (isLoggable(LogLevel.INFO)) {
    log(LogLevel.INFO, throwable, message())
  }
}

inline fun AppLogger.w(
  throwable: Throwable? = null,
  message: () -> String,
) {
  if (isLoggable(LogLevel.WARN)) {
    log(LogLevel.WARN, throwable, message())
  }
}

inline fun AppLogger.e(
  throwable: Throwable? = null,
  message: () -> String,
) {
  if (isLoggable(LogLevel.ERROR)) {
    log(LogLevel.ERROR, throwable, message())
  }
}

/**
 * Process-wide dispatcher holding an immutable snapshot of registered [LogSink]s.
 *
 * Zero sinks are installed by default so pure JVM unit tests never touch `android.util.Log`.
 * Privacy invariant: never log PII, audio data, or speech transcripts.
 */
object AppLog {
  private const val DEFAULT_TAG = "OrthophonApp"

  // Immutable snapshot keeps read-side dispatch lock-free; mutations are serialized via @Synchronized.
  @Volatile
  private var sinks: List<LogSink> = emptyList()

  @Synchronized
  fun install(sink: LogSink) {
    if (sink !in sinks) {
      sinks = sinks + sink
    }
  }

  @Synchronized
  fun uninstall(sink: LogSink) {
    sinks = sinks.filterNot { it === sink }
  }

  @Synchronized
  fun clearSinks() {
    sinks = emptyList()
  }

  fun isLoggable(level: LogLevel): Boolean = sinks.any { it.isLoggable(level) }

  fun dispatch(event: LogEvent) {
    val currentSinks = sinks
    if (currentSinks.isEmpty()) return
    for (sink in currentSinks) {
      if (sink.isLoggable(event.level)) {
        sink.write(event)
      }
    }
  }

  fun logger(tag: String): AppLogger = TaggedAppLogger(tag.ifBlank { DEFAULT_TAG })

  inline fun <reified T : Any> logger(): AppLogger = logger(T::class.simpleName.orEmpty())

  private class TaggedAppLogger(
    override val tag: String,
  ) : AppLogger {
    override fun isLoggable(level: LogLevel): Boolean = AppLog.isLoggable(level)

    override fun log(
      level: LogLevel,
      throwable: Throwable?,
      message: String,
    ) {
      AppLog.dispatch(
        LogEvent(
          level = level,
          tag = tag,
          message = message,
          throwable = throwable,
        ),
      )
    }
  }
}
