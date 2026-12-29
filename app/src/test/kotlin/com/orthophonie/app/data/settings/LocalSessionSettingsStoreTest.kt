package com.orthophonie.app.data.settings

import com.orthophonie.app.domain.usecase.DEFAULT_ROUND_COUNT
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.io.File
import kotlin.io.path.createTempDirectory

class LocalSessionSettingsStoreTest {
  private lateinit var tempDir: File
  private lateinit var store: LocalSessionSettingsStore

  @Before
  fun setUp() {
    tempDir = createTempDirectory("session_settings_store_test").toFile()
    store = LocalSessionSettingsStore(directoryProvider = { tempDir })
  }

  @After
  fun tearDown() {
    tempDir.deleteRecursively()
  }

  @Test
  fun loadRoundCount_missingFile_returnsDefault() {
    assertEquals(DEFAULT_ROUND_COUNT, store.loadRoundCount())
  }

  @Test
  fun saveAndLoadRoundCount_roundTripsValidPresets() {
    listOf(3, 4, 6).forEach { count ->
      store.saveRoundCount(count)
      val reloaded = LocalSessionSettingsStore(directoryProvider = { tempDir }).loadRoundCount()
      assertEquals(count, reloaded)
    }
  }

  @Test
  fun loadRoundCount_corruptOrUnsupportedValue_fallsBackToDefault() {
    val file = File(tempDir, LocalSessionSettingsStore.DEFAULT_FILE_NAME)
    listOf("abc", "0", "5", "99", "").forEach { raw ->
      file.writeText(raw, Charsets.UTF_8)
      assertEquals(DEFAULT_ROUND_COUNT, store.loadRoundCount())
    }
  }

  @Test(expected = IllegalArgumentException::class)
  fun saveRoundCount_unsupportedValue_throws() {
    store.saveRoundCount(5)
  }
}
