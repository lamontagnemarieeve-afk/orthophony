package com.orthophonie.app.data.logging

import com.orthophonie.app.domain.logging.SanitizedCrashReport
import java.io.File

/**
 * Stores at most one [SanitizedCrashReport] in an app-private directory (intended to be
 * `Context.noBackupFilesDir`, excluded from Android Auto Backup and cloud sync).
 *
 * [directoryProvider] is invoked lazily so construction performs zero disk I/O during
 * `Application.onCreate()` (keeping StrictMode disk checks clean).
 */
class LocalCrashReportStore(
  private val directoryProvider: () -> File,
  private val fileName: String = DEFAULT_FILE_NAME,
) {
  fun save(report: SanitizedCrashReport) {
    val dir = directoryProvider()
    if (!dir.exists() && !dir.mkdirs()) return
    val target = File(dir, fileName)
    val temp = File(dir, "$fileName.tmp")
    temp.writeText(report.format(), Charsets.UTF_8)
    if (!temp.renameTo(target)) {
      temp.delete()
      target.writeText(report.format(), Charsets.UTF_8)
    }
  }

  fun readLatest(): String? {
    val target = File(directoryProvider(), fileName)
    return if (target.isFile) target.readText(Charsets.UTF_8) else null
  }

  fun clear() {
    val target = File(directoryProvider(), fileName)
    if (target.exists()) {
      target.delete()
    }
  }

  companion object {
    const val DEFAULT_FILE_NAME = "last_crash.txt"
  }
}
