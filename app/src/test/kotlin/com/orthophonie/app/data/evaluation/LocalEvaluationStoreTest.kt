package com.orthophonie.app.data.evaluation

import com.orthophonie.app.domain.model.EvaluationRecord
import com.orthophonie.app.domain.model.PillarId
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class LocalEvaluationStoreTest {
  @get:Rule
  val temporaryFolder: TemporaryFolder = TemporaryFolder()

  @Test
  fun `Given no saved file, When the history is loaded, Then it is empty`() {
    // Arrange
    val roundResultsStore: LocalEvaluationStore = aRoundResultsStore()

    // Act
    val loadedRounds: List<EvaluationRecord> = roundResultsStore.loadAll()

    // Assert
    loadedRounds.shouldBeEmpty()
  }

  @Test
  fun `Given two saved rounds, When a new store loads the history, Then both are returned in order`() {
    // Arrange
    val lexiconRound: EvaluationRecord = aLexiconRound()
    val morphosyntaxRound: EvaluationRecord = aMorphosyntaxRound()
    givenSavedRounds(lexiconRound, morphosyntaxRound)
    val reopenedStore: LocalEvaluationStore = aRoundResultsStore()

    // Act
    val loadedRounds: List<EvaluationRecord> = reopenedStore.loadAll()

    // Assert
    loadedRounds.shouldContainExactly(lexiconRound, morphosyntaxRound)
  }

  @Test
  fun `Given malformed lines after saved rounds, When the history is loaded, Then they are ignored`() {
    // Arrange
    val lexiconRound: EvaluationRecord = aLexiconRound()
    val morphosyntaxRound: EvaluationRecord = aMorphosyntaxRound()
    givenSavedRounds(lexiconRound, morphosyntaxRound)
    givenSavedLines("CORRUPT_LINE", "UNKNOWN\t1\t3000", "LEXICON\t9\t4000")
    val reopenedStore: LocalEvaluationStore = aRoundResultsStore()

    // Act
    val loadedRounds: List<EvaluationRecord> = reopenedStore.loadAll()

    // Assert
    loadedRounds.shouldContainExactly(lexiconRound, morphosyntaxRound)
  }

  @Test
  fun `Given saved rounds, When the history is cleared, Then it is empty`() {
    // Arrange
    givenSavedRounds(aLexiconRound(), aMorphosyntaxRound())
    val roundResultsStore: LocalEvaluationStore = aRoundResultsStore()

    // Act
    roundResultsStore.clear()

    // Assert
    roundResultsStore.loadAll().shouldBeEmpty()
  }

  private fun aRoundResultsStore(): LocalEvaluationStore =
    LocalEvaluationStore(directoryProvider = { temporaryFolder.root })

  private fun aLexiconRound(): EvaluationRecord =
    EvaluationRecord(PillarId.LEXICON, firstTrySuccess = true, timestampMs = 1_000L)

  private fun aMorphosyntaxRound(): EvaluationRecord =
    EvaluationRecord(PillarId.MORPHOSYNTAX, firstTrySuccess = false, timestampMs = 2_000L)

  private fun givenSavedRounds(vararg savedRounds: EvaluationRecord) {
    val roundResultsStore: LocalEvaluationStore = aRoundResultsStore()
    savedRounds.forEach(roundResultsStore::append)
  }

  private fun givenSavedLines(vararg savedLines: String) {
    val historyFile: File = File(temporaryFolder.root, LocalEvaluationStore.DEFAULT_FILE_NAME)
    historyFile.appendText(savedLines.joinToString(separator = "\n", postfix = "\n"))
  }
}
