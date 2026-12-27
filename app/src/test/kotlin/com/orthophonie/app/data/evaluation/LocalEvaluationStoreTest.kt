package com.orthophonie.app.data.evaluation

import com.orthophonie.app.domain.model.EvaluationRecord
import com.orthophonie.app.domain.model.PillarId
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File
import kotlin.io.path.createTempDirectory

class LocalEvaluationStoreTest {
  private lateinit var tempDir: File
  private lateinit var store: LocalEvaluationStore

  @Before
  fun setUp() {
    tempDir = createTempDirectory("eval_store_test").toFile()
    store = LocalEvaluationStore(directoryProvider = { tempDir })
  }

  @After
  fun tearDown() {
    tempDir.deleteRecursively()
  }

  @Test
  fun loadAll_missingFile_returnsEmptyList() {
    assertTrue(store.loadAll().isEmpty())
  }

  @Test
  fun appendLoadAndClear_roundTripsRecordsAndIgnoresMalformedLines() {
    val first = EvaluationRecord(PillarId.LEXICON, firstTrySuccess = true, timestampMs = 1_000L)
    val second = EvaluationRecord(PillarId.MORPHOSYNTAX, firstTrySuccess = false, timestampMs = 2_000L)

    store.append(first)
    store.append(second)
    val corruptedLines =
      listOf(
        "CORRUPT_LINE",
        "UNKNOWN\t1\t3000",
        "LEXICON\t9\t4000",
      ).joinToString(separator = "\n", postfix = "\n")
    File(tempDir, LocalEvaluationStore.DEFAULT_FILE_NAME).appendText(corruptedLines)

    val loaded = LocalEvaluationStore(directoryProvider = { tempDir }).loadAll()
    assertEquals(listOf(first, second), loaded)

    store.clear()
    assertTrue(store.loadAll().isEmpty())
  }
}
