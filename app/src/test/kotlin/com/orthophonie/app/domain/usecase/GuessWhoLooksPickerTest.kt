package com.orthophonie.app.domain.usecase

import com.orthophonie.app.data.guesswho.BuiltInGuessWhoCatalog
import com.orthophonie.app.domain.model.GuessWhoCharacterId
import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.random.Random

class GuessWhoLooksPickerTest {
  private val characters = BuiltInGuessWhoCatalog.getCharacters()
  private val wholeCast = GuessWhoCharacterId.entries.toSet()

  @Test
  fun everyModeCarriesLooksForTheWholeCast() {
    val shortSession = SessionConfig(roundCount = 3)

    assertEquals(wholeCast, GuessWhoSessionEngine.createSession(characters, Random(1), shortSession).looks.keys)
    assertEquals(
      wholeCast,
      GuessWhoDescribeEngine.createSession(characters, Random(1), sessionConfig = shortSession).looks.keys,
    )
    assertEquals(wholeCast, GuessWhoVoiceEngine.createSession(characters, Random(1)).looks.keys)
  }

  @Test
  fun voiceSessionTakesTheLooksOfTheDescribeSessionItBuilds() {
    assertEquals(
      GuessWhoDescribeEngine.createSession(characters, Random(5)).looks,
      GuessWhoVoiceEngine.createSession(characters, Random(5)).looks,
    )
  }
}
