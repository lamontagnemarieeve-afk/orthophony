package com.orthophonie.app.ui.audio

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SpeakInTurnTest {
  private val words = listOf("savon", "chat", "eau")

  /** [outcome] decides each word's result; null means the engine never reports back. */
  private class FakePrompter(
    private val outcome: (String) -> Boolean?,
  ) : SpeechPrompter {
    val spoken = mutableListOf<String>()
    override val isAvailable = true

    override fun speak(text: String) {
      spoken += text
    }

    override fun speak(
      text: String,
      onFinished: (Boolean) -> Unit,
    ) {
      speak(text)
      outcome(text)?.let(onFinished)
    }
  }

  @Test
  fun saysEveryWordInOrder() =
    runBlocking {
      val prompter = FakePrompter { true }
      val shown = mutableListOf<Int>()

      assertTrue(prompter.speakInTurn(words, pauseMs = 0) { shown += it })
      assertEquals(words, prompter.spoken)
      assertEquals(listOf(0, 1, 2), shown)
    }

  @Test
  fun stopsAtTheFirstWordThatWasNotSaid() =
    runBlocking {
      val prompter = FakePrompter { it != "chat" }

      assertFalse(prompter.speakInTurn(words, pauseMs = 0) {})
      assertEquals(listOf("savon", "chat"), prompter.spoken)
    }

  @Test
  fun givesUpWhenTheEngineNeverReportsBack() =
    runBlocking {
      val prompter = FakePrompter { null }

      assertFalse(prompter.speakInTurn(words, pauseMs = 0, timeoutMs = 20) {})
      assertEquals(listOf("savon"), prompter.spoken)
    }
}
