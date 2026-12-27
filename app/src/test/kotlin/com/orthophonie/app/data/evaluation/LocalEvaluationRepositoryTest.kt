package com.orthophonie.app.data.evaluation

import com.orthophonie.app.domain.model.PillarId
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File
import kotlin.io.path.createTempDirectory

class LocalEvaluationRepositoryTest {
  private lateinit var tempDir: File
  private var nextClock = 100L

  @Before
  fun setUp() {
    tempDir = createTempDirectory("eval_repo_test").toFile()
  }

  @After
  fun tearDown() {
    tempDir.deleteRecursively()
  }

  @Test
  fun recordLoadAndReset_persistAcrossRepositoryInstances() =
    runBlocking {
      val repo =
        LocalEvaluationRepository(
          store = LocalEvaluationStore(directoryProvider = { tempDir }),
          ioDispatcher = Dispatchers.Unconfined,
          clockMs = { nextClock++ },
        )

      repo.recordRound(PillarId.LEXICON, firstTrySuccess = true)
      repo.recordRound(PillarId.MORPHOSYNTAX, firstTrySuccess = false)
      assertEquals(2, repo.records.value.size)

      val reloaded =
        LocalEvaluationRepository(
          store = LocalEvaluationStore(directoryProvider = { tempDir }),
          ioDispatcher = Dispatchers.Unconfined,
        )
      reloaded.load()
      assertEquals(repo.records.value, reloaded.records.value)

      reloaded.reset()
      assertTrue(reloaded.records.value.isEmpty())

      val afterReset =
        LocalEvaluationRepository(
          store = LocalEvaluationStore(directoryProvider = { tempDir }),
          ioDispatcher = Dispatchers.Unconfined,
        )
      afterReset.load()
      assertTrue(afterReset.records.value.isEmpty())
    }
}
