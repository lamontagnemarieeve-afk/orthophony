package com.orthophonie.app.ui.audio

import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldContainExactly
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import org.junit.Test

class SpeakInTurnTest {
  private val words: List<String> = listOf("savon", "chat", "eau")

  @Test
  fun `Given an engine that says every word, When the words are spoken in turn, Then all are said in order`(): Unit =
    runBlocking {
      // Arrange
      val spokenWords: MutableList<String> = mutableListOf()
      val speechPrompter: SpeechPrompter = givenPrompterReporting(spokenWords) { true }

      // Act
      val allSaid: Boolean = speechPrompter.speakInTurn(words, pauseMs = 0) {}

      // Assert
      allSaid.shouldBeTrue()
      spokenWords shouldContainExactly words
    }

  @Test
  fun `Given an engine that says every word, When the words are spoken in turn, Then each one is shown`(): Unit =
    runBlocking {
      // Arrange
      val speechPrompter: SpeechPrompter = givenPrompterReporting(mutableListOf()) { true }
      val shownIndices: MutableList<Int> = mutableListOf()

      // Act
      speechPrompter.speakInTurn(words, pauseMs = 0) { shownIndices += it }

      // Assert
      shownIndices.shouldContainExactly(0, 1, 2)
    }

  @Test
  fun `Given the second word cannot be said, When the words are spoken in turn, Then it stops there`(): Unit =
    runBlocking {
      // Arrange
      val spokenWords: MutableList<String> = mutableListOf()
      val speechPrompter: SpeechPrompter = givenPrompterReporting(spokenWords) { it != "chat" }

      // Act
      val allSaid: Boolean = speechPrompter.speakInTurn(words, pauseMs = 0) {}

      // Assert
      allSaid.shouldBeFalse()
      spokenWords.shouldContainExactly("savon", "chat")
    }

  @Test
  fun `Given an engine that never reports back, When the words are spoken in turn, Then it gives up`(): Unit =
    runBlocking {
      // Arrange
      val spokenWords: MutableList<String> = mutableListOf()
      val speechPrompter: SpeechPrompter = givenPrompterReporting(spokenWords) { null }

      // Act
      val allSaid: Boolean = speechPrompter.speakInTurn(words, pauseMs = 0, timeoutMs = 20) {}

      // Assert
      allSaid.shouldBeFalse()
      spokenWords.shouldContainExactly("savon")
    }

  /** [outcome] decides each word's result; null means the engine never reports back. */
  private fun givenPrompterReporting(
    spokenWords: MutableList<String>,
    outcome: (String) -> Boolean?,
  ): SpeechPrompter =
    mockk {
      every { speak(any(), any()) } answers {
        val word: String = firstArg()
        spokenWords += word
        outcome(word)?.let(secondArg<(Boolean) -> Unit>())
      }
    }
}
