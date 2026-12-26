package com.orthophonie.app.domain.logging

import java.util.concurrent.atomic.AtomicBoolean

/**
 * Privacy-safe representation of an uncaught exception.
 *
 * Excludes all exception, cause, and suppressed messages to prevent accidental PII,
 * file-path, or speech-transcript leakage into local crash diagnostics.
 */
data class SanitizedCrashReport(
  val timestampMs: Long,
  val appVersion: String,
  val threadName: String,
  val exceptionType: String,
  val causeTypes: List<String>,
  val stackFrames: List<String>,
) {
  fun format(): String =
    buildString {
      appendLine("timestampMs=$timestampMs")
      appendLine("appVersion=$appVersion")
      appendLine("thread=$threadName")
      appendLine("exception=$exceptionType")
      if (causeTypes.isNotEmpty()) {
        appendLine("causes=${causeTypes.joinToString(" -> ")}")
      }
      for (frame in stackFrames) {
        appendLine("at $frame")
      }
    }

  companion object {
    const val MAX_FRAMES = 32
    const val MAX_CAUSE_DEPTH = 5
    const val MAX_THREAD_NAME_LENGTH = 64
    private const val UNKNOWN_FILE = "UnknownSource"

    fun fromThrowable(
      throwable: Throwable,
      threadName: String,
      timestampMs: Long,
      appVersion: String,
    ): SanitizedCrashReport {
      val seen = mutableListOf(throwable)
      val causeTypes = mutableListOf<String>()
      var current = throwable.cause
      while (current != null && causeTypes.size < MAX_CAUSE_DEPTH && seen.none { it === current }) {
        seen += current
        causeTypes += current.javaClass.name
        current = current.cause
      }
      val frames =
        throwable.stackTrace
          .take(MAX_FRAMES)
          .map { frame ->
            val file = frame.fileName ?: UNKNOWN_FILE
            "${frame.className}.${frame.methodName}($file:${frame.lineNumber})"
          }
      return SanitizedCrashReport(
        timestampMs = timestampMs,
        appVersion = appVersion,
        threadName = sanitizeThreadName(threadName),
        exceptionType = throwable.javaClass.name,
        causeTypes = causeTypes,
        stackFrames = frames,
      )
    }

    private fun sanitizeThreadName(raw: String): String =
      raw
        .map { ch -> if (ch.isISOControl()) ' ' else ch }
        .joinToString("")
        .take(MAX_THREAD_NAME_LENGTH)
  }
}

/**
 * Offline-first [Thread.UncaughtExceptionHandler] that records a [SanitizedCrashReport] locally
 * before delegating to [previousHandler].
 *
 * Guarantees at-most-once report capture per handler instance to prevent re-entrancy loops,
 * and always forwards the original throwable to [previousHandler] in a `finally` block.
 */
class PrivacySafeCrashHandler(
  private val previousHandler: Thread.UncaughtExceptionHandler?,
  private val appVersion: String,
  private val onReport: (SanitizedCrashReport) -> Unit,
  private val logger: AppLogger = AppLog.logger<PrivacySafeCrashHandler>(),
  private val clockMs: () -> Long = { System.currentTimeMillis() },
) : Thread.UncaughtExceptionHandler {
  private val recorded = AtomicBoolean(false)

  override fun uncaughtException(
    thread: Thread,
    throwable: Throwable,
  ) {
    try {
      if (recorded.compareAndSet(false, true)) {
        val report =
          SanitizedCrashReport.fromThrowable(
            throwable = throwable,
            threadName = thread.name,
            timestampMs = clockMs(),
            appVersion = appVersion,
          )
        // Log only sanitized metadata without attaching the raw Throwable (which may carry PII).
        logger.e { "Uncaught exception: ${report.exceptionType} on thread ${report.threadName}" }
        onReport(report)
      }
    } catch (
      @Suppress("TooGenericExceptionCaught") _: Throwable,
    ) {
      // Never let diagnostics failure mask the original crash or block previousHandler delegation.
    } finally {
      previousHandler?.uncaughtException(thread, throwable)
    }
  }
}
