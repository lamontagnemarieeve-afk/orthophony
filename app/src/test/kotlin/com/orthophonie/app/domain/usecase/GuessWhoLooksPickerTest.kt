package com.orthophonie.app.domain.usecase

import com.orthophonie.app.data.guesswho.BuiltInGuessWhoCatalog
import com.orthophonie.app.domain.model.GuessWhoCharacter
import com.orthophonie.app.domain.model.GuessWhoCharacterId
import com.orthophonie.app.domain.model.GuessWhoDescribeSessionState
import com.orthophonie.app.domain.model.GuessWhoSessionState
import com.orthophonie.app.domain.model.GuessWhoVoiceSessionState
import io.kotest.matchers.shouldBe
import org.junit.Test
import kotlin.random.Random

class GuessWhoLooksPickerTest {
  private val builtInCast: List<GuessWhoCharacter> = BuiltInGuessWhoCatalog.getCharacters()
  private val wholeCast: Set<GuessWhoCharacterId> = GuessWhoCharacterId.entries.toSet()

  @Test
  fun `Given a three-round setting, When a receptive session starts, Then the whole cast has looks`() {
    // Arrange
    val threeRounds: SessionConfig = SessionConfig(roundCount = 3)

    // Act
    val receptiveSession: GuessWhoSessionState =
      GuessWhoSessionEngine.createSession(builtInCast, Random(1), threeRounds)

    // Assert
    receptiveSession.looks.keys shouldBe wholeCast
  }

  @Test
  fun `Given a three-round setting, When a describe session starts, Then the whole cast has looks`() {
    // Arrange
    val threeRounds: SessionConfig = SessionConfig(roundCount = 3)

    // Act
    val describeSession: GuessWhoDescribeSessionState =
      GuessWhoDescribeEngine.createSession(builtInCast, Random(1), sessionConfig = threeRounds)

    // Assert
    describeSession.looks.keys shouldBe wholeCast
  }

  @Test
  fun `Given the built-in cast, When a voice session starts, Then the whole cast has looks`() {
    // Arrange
    val seededRandom: Random = Random(1)

    // Act
    val voiceSession: GuessWhoVoiceSessionState = GuessWhoVoiceEngine.createSession(builtInCast, seededRandom)

    // Assert
    voiceSession.looks.keys shouldBe wholeCast
  }
}
