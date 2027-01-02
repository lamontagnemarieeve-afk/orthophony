package com.orthophonie.app.data.evaluation

import com.orthophonie.app.domain.model.EvaluationRecord
import com.orthophonie.app.domain.model.PillarId
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class LocalEvaluationRepositoryTest {
  @get:Rule
  val storageFolder: TemporaryFolder = TemporaryFolder()

  @Test
  fun `Given a saved round, When a new round is recorded, Then both are in the history`(): Unit =
    runBlocking {
      // Arrange
      val savedRound: EvaluationRecord = aRoundResult(PillarId.LEXICON)
      val roundResultsStore: LocalEvaluationStore = givenStoreContaining(savedRound)
      val roundResultsRepository: LocalEvaluationRepository = aRoundResultsRepository(roundResultsStore)

      // Act
      roundResultsRepository.recordRound(PillarId.MORPHOSYNTAX, firstTrySuccess = false)

      // Assert
      roundResultsRepository.recordedPillars().shouldContainExactly(PillarId.LEXICON, PillarId.MORPHOSYNTAX)
    }

  @Test
  fun `Given recorded rounds, When the app restarts, Then the same history is loaded`(): Unit =
    runBlocking {
      // Arrange
      val previousRepository: LocalEvaluationRepository = givenRecordedRounds(PillarId.LEXICON, PillarId.MORPHOSYNTAX)
      val restartedRepository: LocalEvaluationRepository = aRoundResultsRepository(aRoundResultsStore())

      // Act
      restartedRepository.load()

      // Assert
      restartedRepository.recordedPillars().shouldContainExactly(PillarId.LEXICON, PillarId.MORPHOSYNTAX)
      restartedRepository.records.value shouldBe previousRepository.records.value
    }

  @Test
  fun `Given recorded rounds, When the history is reset, Then it is empty`(): Unit =
    runBlocking {
      // Arrange
      val roundResultsRepository: LocalEvaluationRepository = givenRecordedRounds(PillarId.LEXICON)

      // Act
      roundResultsRepository.reset()

      // Assert
      roundResultsRepository.records.value.shouldBeEmpty()
    }

  @Test
  fun `Given a reset history, When the app restarts, Then the history stays empty`(): Unit =
    runBlocking {
      // Arrange
      givenRecordedRounds(PillarId.LEXICON).reset()
      val restartedRepository: LocalEvaluationRepository = aRoundResultsRepository(aRoundResultsStore())

      // Act
      restartedRepository.load()

      // Assert
      restartedRepository.records.value.shouldBeEmpty()
    }

  private fun aRoundResult(pillarId: PillarId): EvaluationRecord =
    EvaluationRecord(pillarId, firstTrySuccess = true, timestampMs = 1L)

  private fun givenStoreContaining(vararg savedRounds: EvaluationRecord): LocalEvaluationStore =
    mockk {
      every { loadAll() } returns savedRounds.toList()
      justRun { append(any()) }
    }

  private fun aRoundResultsStore(): LocalEvaluationStore =
    LocalEvaluationStore(directoryProvider = { storageFolder.root })

  private fun aRoundResultsRepository(roundResultsStore: LocalEvaluationStore): LocalEvaluationRepository =
    LocalEvaluationRepository(store = roundResultsStore, ioDispatcher = Dispatchers.Unconfined)

  private suspend fun givenRecordedRounds(vararg pillarIds: PillarId): LocalEvaluationRepository {
    val roundResultsRepository: LocalEvaluationRepository = aRoundResultsRepository(aRoundResultsStore())
    pillarIds.forEach { roundResultsRepository.recordRound(it, firstTrySuccess = true) }
    return roundResultsRepository
  }

  private fun LocalEvaluationRepository.recordedPillars(): List<PillarId> = records.value.map { it.pillarId }
}
