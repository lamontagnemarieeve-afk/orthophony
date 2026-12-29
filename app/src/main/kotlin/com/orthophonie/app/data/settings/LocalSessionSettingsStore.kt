package com.orthophonie.app.data.settings

import com.orthophonie.app.domain.usecase.AVAILABLE_ROUND_COUNTS
import com.orthophonie.app.domain.usecase.DEFAULT_ROUND_COUNT
import java.io.File

/**
 * Persists caregiver/clinician session dosage settings in an app-private directory (intended to be
 * `Context.noBackupFilesDir`, excluded from Android Auto Backup and cloud sync).
 *
 * Format: single integer matching one of [AVAILABLE_ROUND_COUNTS]. Zero PII is written.
 * [directoryProvider] is invoked lazily so construction performs zero disk I/O (StrictMode-clean).
 */
class LocalSessionSettingsStore(
  private val directoryProvider: () -> File,
  private val fileName: String = DEFAULT_FILE_NAME,
) {
  fun loadRoundCount(): Int {
    val file = File(directoryProvider(), fileName)
    if (!file.isFile) return DEFAULT_ROUND_COUNT
    val parsed = file.readText(Charsets.UTF_8).trim().toIntOrNull()
    return if (parsed != null && parsed in AVAILABLE_ROUND_COUNTS) parsed else DEFAULT_ROUND_COUNT
  }

  fun saveRoundCount(roundCount: Int) {
    require(roundCount in AVAILABLE_ROUND_COUNTS) {
      "roundCount must be one of $AVAILABLE_ROUND_COUNTS, found $roundCount."
    }
    val dir = directoryProvider()
    if (!dir.exists() && !dir.mkdirs()) return
    val file = File(dir, fileName)
    file.writeText("$roundCount\n", Charsets.UTF_8)
  }

  companion object {
    const val DEFAULT_FILE_NAME = "session_settings.txt"
  }
}
