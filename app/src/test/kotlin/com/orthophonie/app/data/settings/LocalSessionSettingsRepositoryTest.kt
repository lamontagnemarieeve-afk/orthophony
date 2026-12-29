package com.orthophonie.app.data.settings

import com.orthophonie.app.domain.usecase.DEFAULT_ROUND_COUNT
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.io.File
import kotlin.io.path.createTempDirectory

class LocalSessionSettingsRepositoryTest {
  private lateinit var tempDir: File

  @Before
  fun setUp() {
    tempDir = createTempDirectory("session_settings_repo_test").toFile()
  }

  @After
  fun tearDown() {
    tempDir.deleteRecursively()
  }

  @Test
  fun setAndLoad_persistAcrossRepositoryInstances() =
    runBlocking {
      val repo =
        LocalSessionSettingsRepository(
          store = LocalSessionSettingsStore(directoryProvider = { tempDir }),
          ioDispatcher = Dispatchers.Unconfined,
        )
      assertEquals(DEFAULT_ROUND_COUNT, repo.roundCount.value)

      repo.setRoundCount(3)
      assertEquals(3, repo.roundCount.value)

      val reloaded =
        LocalSessionSettingsRepository(
          store = LocalSessionSettingsStore(directoryProvider = { tempDir }),
          ioDispatcher = Dispatchers.Unconfined,
        )
      reloaded.load()
      assertEquals(3, reloaded.roundCount.value)
    }

  @Test
  fun setBeforeLoad_isNotOverwrittenBySubsequentLoad() =
    runBlocking {
      val store = LocalSessionSettingsStore(directoryProvider = { tempDir })
      store.saveRoundCount(6)

      val repo =
        LocalSessionSettingsRepository(
          store = store,
          ioDispatcher = Dispatchers.Unconfined,
        )
      repo.setRoundCount(4)
      repo.load()
      assertEquals(4, repo.roundCount.value)
    }

  @Test(expected = IllegalArgumentException::class)
  fun setRoundCount_unsupportedValue_throws(): Unit =
    runBlocking {
      val repo =
        LocalSessionSettingsRepository(
          store = LocalSessionSettingsStore(directoryProvider = { tempDir }),
          ioDispatcher = Dispatchers.Unconfined,
        )
      repo.setRoundCount(2)
    }
}
