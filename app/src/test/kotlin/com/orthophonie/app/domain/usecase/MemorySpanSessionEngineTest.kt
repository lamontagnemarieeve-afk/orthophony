package com.orthophonie.app.domain.usecase

import com.orthophonie.app.domain.model.LexiconWordId
import com.orthophonie.app.domain.model.MemorySpanAnswerResult
import com.orthophonie.app.domain.model.MemorySpanRound
import com.orthophonie.app.domain.model.MemorySpanSessionState
import com.orthophonie.app.domain.model.MemorySpanStepType
import com.orthophonie.app.fixtures.completeCurrentRound
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe
import org.junit.Test
import kotlin.random.Random

class MemorySpanSessionEngineTest {
  @Test
  fun `Given each offered session length, When a session starts, Then the difficulty ramp is kept`() {
    // Arrange
    val two: MemorySpanStepType = MemorySpanStepType.TWO_ITEMS
    val twoPlus: MemorySpanStepType = MemorySpanStepType.TWO_ITEMS_WITH_DISTRACTOR
    val three: MemorySpanStepType = MemorySpanStepType.THREE_ITEMS_WITH_DISTRACTOR
    val expectedRamps: Map<Int, List<MemorySpanStepType>> =
      mapOf(
        3 to listOf(two, twoPlus, three),
        4 to listOf(two, two, twoPlus, three),
        6 to listOf(two, two, twoPlus, twoPlus, three, three),
      )

    // Act
    val actualRamps: Map<Int, List<MemorySpanStepType>> =
      AVAILABLE_ROUND_COUNTS.associateWith { roundCount -> aSession(roundCount).rounds.map { it.stepType } }

    // Assert
    actualRamps shouldBe expectedRamps
  }

  @Test
  fun `Given each offered session length, When a session starts, Then each round has its words and distractors`() {
    // Arrange
    val roundCounts: List<Int> = AVAILABLE_ROUND_COUNTS

    // Act
    val rounds: List<MemorySpanRound> = roundCounts.flatMap { aSession(it).rounds }

    // Assert
    rounds.forEach { round ->
      round.sequence.size shouldBe round.stepType.spanLength
      round.options.toSet().size shouldBe round.stepType.spanLength + round.stepType.distractorCount
      round.options shouldContainAll round.sequence
    }
  }

  @Test
  fun `Given a two-word sequence, When the first word is tapped, Then the round is not yet complete`() {
    // Arrange
    val session: MemorySpanSessionState = aSession()

    // Act
    val afterTap: MemorySpanSessionState = tap(session, session.currentRound!!.sequence[0])

    // Assert
    afterTap.currentRound!!.isCompleted shouldBe false
  }

  @Test
  fun `Given the first word is placed, When it is tapped again, Then the tap is ignored`() {
    // Arrange
    val session: MemorySpanSessionState = aSession()
    val firstWord: LexiconWordId = session.currentRound!!.sequence[0]
    val afterFirstTap: MemorySpanSessionState = tap(session, firstWord)

    // Act
    val wasIgnored: Boolean = MemorySpanSessionEngine.submitSelection(afterFirstTap, firstWord).wasIgnored

    // Assert
    wasIgnored shouldBe true
  }

  @Test
  fun `Given the first word is placed, When the second is tapped, Then the round is complete without error`() {
    // Arrange
    val session: MemorySpanSessionState = aSession()
    val sequence: List<LexiconWordId> = session.currentRound!!.sequence
    val afterFirstTap: MemorySpanSessionState = tap(session, sequence[0])

    // Act
    val afterSecondTap: MemorySpanSessionState = tap(afterFirstTap, sequence[1])

    // Assert
    afterSecondTap.currentRound!!.isCompleted shouldBe true
    afterSecondTap.currentRound!!.hadIncorrectAttempt shouldBe false
  }

  @Test
  fun `Given a new round, When the second word is tapped first, Then it is wrong but stays available`() {
    // Arrange
    val session: MemorySpanSessionState = aSession()
    val secondWord: LexiconWordId = session.currentRound!!.sequence[1]

    // Act
    val wrongTap: MemorySpanAnswerResult = MemorySpanSessionEngine.submitSelection(session, secondWord)

    // Assert
    wrongTap.isCorrect shouldBe false
    wrongTap.state.currentRound!!
      .eliminatedOptionIds
      .toList()
      .shouldBeEmpty()
  }

  @Test
  fun `Given an out-of-order tap, When the sequence is then tapped in order, Then the round completes`() {
    // Arrange
    val session: MemorySpanSessionState = aSession()
    val afterWrongTap: MemorySpanSessionState = tap(session, session.currentRound!!.sequence[1])

    // Act
    val completed: MemorySpanSessionState = completeCurrentRound(afterWrongTap)

    // Assert
    completed.currentRound!!.isCompleted shouldBe true
    completed.currentRound!!.hadIncorrectAttempt shouldBe true
  }

  @Test
  fun `Given a round with a distractor, When the distractor is tapped, Then it is eliminated`() {
    // Arrange
    val session: MemorySpanSessionState = onFirstDistractorRound()
    val distractor: LexiconWordId = distractorOf(session)

    // Act
    val afterTap: MemorySpanSessionState = tap(session, distractor)

    // Assert
    afterTap.currentRound!!.eliminatedOptionIds shouldBe setOf(distractor)
  }

  @Test
  fun `Given an eliminated distractor, When it is tapped again, Then the tap is ignored`() {
    // Arrange
    val session: MemorySpanSessionState = onFirstDistractorRound()
    val distractor: LexiconWordId = distractorOf(session)
    val afterTap: MemorySpanSessionState = tap(session, distractor)

    // Act
    val wasIgnored: Boolean = MemorySpanSessionEngine.submitSelection(afterTap, distractor).wasIgnored

    // Assert
    wasIgnored shouldBe true
  }

  @Test
  fun `Given repeated errors on a round, When advancing, Then the next sequence is shortened`() {
    // Arrange
    val session: MemorySpanSessionState = withRepeatedErrorsThenCompleted()
    val plannedRound: MemorySpanRound = session.rounds[2]

    // Act
    val next: MemorySpanSessionState = MemorySpanSessionEngine.advanceToNextRound(session)

    // Assert
    val easedRound: MemorySpanRound = next.currentRound!!
    easedRound.isStepDownApplied shouldBe true
    easedRound.stepType shouldBe MemorySpanStepType.TWO_ITEMS_WITH_DISTRACTOR
    easedRound.sequence shouldBe plannedRound.sequence.take(2)
    easedRound.options.size shouldBe 3
    easedRound.options shouldNotContain plannedRound.sequence[2]
  }

  private fun aSession(roundCount: Int = DEFAULT_ROUND_COUNT): MemorySpanSessionState =
    MemorySpanSessionEngine.createSession(
      words = LexiconWordId.entries,
      random = Random(42),
      sessionConfig = SessionConfig(roundCount = roundCount),
    )

  private fun tap(
    session: MemorySpanSessionState,
    wordId: LexiconWordId,
  ): MemorySpanSessionState = MemorySpanSessionEngine.submitSelection(session, wordId).state

  /** Round 2 of a 3-round session is the first one with a distractor. */
  private fun onFirstDistractorRound(): MemorySpanSessionState =
    MemorySpanSessionEngine.advanceToNextRound(completeCurrentRound(aSession(roundCount = 3)))

  private fun distractorOf(session: MemorySpanSessionState): LexiconWordId {
    val round: MemorySpanRound = session.currentRound!!
    return round.options.single { it !in round.sequence }
  }

  private fun withRepeatedErrorsThenCompleted(): MemorySpanSessionState {
    val onRound: MemorySpanSessionState = onFirstDistractorRound()
    val wrongWord: LexiconWordId = onRound.currentRound!!.sequence[1]
    val afterErrors: MemorySpanSessionState =
      (1..DEFAULT_STEP_DOWN_ERROR_THRESHOLD).fold(onRound) { current, _ -> tap(current, wrongWord) }
    return completeCurrentRound(afterErrors)
  }
}
