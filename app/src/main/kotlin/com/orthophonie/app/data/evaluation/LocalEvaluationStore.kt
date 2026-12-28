package com.orthophonie.app.data.evaluation

import com.orthophonie.app.domain.model.EvaluationRecord
import com.orthophonie.app.domain.model.PillarId
import java.io.File

/**
 * Persists append-only [EvaluationRecord] rows in an app-private directory (intended to be
 * `Context.noBackupFilesDir`, excluded from Android Auto Backup and cloud sync).
 *
 * Format per line: `<PillarId.name>\t<1|0>\t<timestampMs>`. Zero PII is written.
 * [directoryProvider] is invoked lazily so construction performs zero disk I/O (StrictMode-clean).
 */
class LocalEvaluationStore(
  private val directoryProvider: () -> File,
  private val fileName: String = DEFAULT_FILE_NAME,
) {
  fun loadAll(): List<EvaluationRecord> {
    val file = File(directoryProvider(), fileName)
    if (!file.isFile) return emptyList()
    return file
      .readLines(Charsets.UTF_8)
      .mapNotNull(::parseLine)
  }

  fun append(record: EvaluationRecord) {
    val dir = directoryProvider()
    if (!dir.exists() && !dir.mkdirs()) return
    val file = File(dir, fileName)
    file.appendText(formatLine(record) + "\n", Charsets.UTF_8)
  }

  fun clear() {
    val file = File(directoryProvider(), fileName)
    if (file.exists()) {
      file.delete()
    }
  }

  private fun formatLine(record: EvaluationRecord): String {
    val flag = if (record.firstTrySuccess) "1" else "0"
    return "${record.pillarId.name}\t$flag\t${record.timestampMs}"
  }

  private fun parseLine(line: String): EvaluationRecord? {
    val parts = line.trim().split('\t')
    val pillarId =
      parts.takeIf { it.size == FIELD_COUNT }?.let {
        PillarId.entries.firstOrNull { p ->
          p.name == it[0]
        }
      }
    val firstTrySuccess =
      when (parts.getOrNull(1)) {
        "1" -> true
        "0" -> false
        else -> null
      }
    val timestampMs = parts.getOrNull(2)?.toLongOrNull()
    return if (pillarId != null && firstTrySuccess != null && timestampMs != null) {
      EvaluationRecord(
        pillarId = pillarId,
        firstTrySuccess = firstTrySuccess,
        timestampMs = timestampMs,
      )
    } else {
      null
    }
  }

  companion object {
    const val DEFAULT_FILE_NAME = "pillar_evaluation.tsv"
    private const val FIELD_COUNT = 3
  }
}
