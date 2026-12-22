package com.orthophonie.app.data.logging

import android.util.Log
import com.orthophonie.app.domain.logging.LogEvent
import com.orthophonie.app.domain.logging.LogLevel
import com.orthophonie.app.domain.logging.LogSink

/**
 * [LogSink] forwarding events at or above [minLevel] to Android Logcat.
 */
class AndroidLogSink(
  private val minLevel: LogLevel = LogLevel.DEBUG,
) : LogSink {
  override fun isLoggable(level: LogLevel): Boolean = level >= minLevel

  override fun write(event: LogEvent) {
    if (!isLoggable(event.level)) return
    val throwable = event.throwable
    when (event.level) {
      LogLevel.VERBOSE -> {
        if (throwable != null) Log.v(event.tag, event.message, throwable) else Log.v(event.tag, event.message)
      }

      LogLevel.DEBUG -> {
        if (throwable != null) Log.d(event.tag, event.message, throwable) else Log.d(event.tag, event.message)
      }

      LogLevel.INFO -> {
        if (throwable != null) Log.i(event.tag, event.message, throwable) else Log.i(event.tag, event.message)
      }

      LogLevel.WARN -> {
        if (throwable != null) Log.w(event.tag, event.message, throwable) else Log.w(event.tag, event.message)
      }

      LogLevel.ERROR -> {
        if (throwable != null) Log.e(event.tag, event.message, throwable) else Log.e(event.tag, event.message)
      }
    }
  }
}
