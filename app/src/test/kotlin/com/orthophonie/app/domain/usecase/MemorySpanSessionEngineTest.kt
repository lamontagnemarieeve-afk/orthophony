package com.orthophonie.app.domain.usecase

import com.orthophonie.app.domain.model.LexiconWordId
import com.orthophonie.app.domain.model.MemorySpanSessionState
import com.orthophonie.app.domain.model.MemorySpanStepType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class MemorySpanSessionEngineTest {
  @Test
  fun everySessionLengthSetting_keepsTheDifficultyRamp() {
    val two = MemorySpanStepType.TWO_ITEMS
    val twoPlus = MemorySpanStepType.TWO_ITEMS_WITH_DISTRACTOR
    val three = MemorySpanStepType.THREE_ITEMS_WITH_DISTRACTOR
    val expected =
      mapOf(
        3 to listOf(two, twoPlus, three),
        4 to listOf(two, two, twoPlus, three),
        6 to listOf(two, two, twoPlus, twoPlus, three, three),
      )

    assertEquals(AVAILABLE_ROUND_COUNTS.toSet(), expected.keys)
    expected.forEach { (roundCount, steps) ->
      val rounds = session(roundCount).rounds
      assertEquals(steps, rounds.map { it.stepType })
      rounds.forEach { round ->
        assertEquals(round.stepType.spanLength, round.sequence.size)
        assertEquals(round.stepType.spanLength + round.stepType.distractorCount, round.options.toSet().size)
        assertTrue(round.options.containsAll(round.sequence))
      }
    }
  }

  @Test
  fun tapsInOrder_completeTheRound() {
    var state = session()
    val sequence = state.currentRound!!.sequence

    state = MemorySpanSessionEngine.submitSelection(state, sequence[0]).state
    assertFalse(state.currentRound!!.isCompleted)
    assertTrue(MemorySpanSessionEngine.submitSelection(state, sequence[0]).wasIgnored)

    state = MemorySpanSessionEngine.submitSelection(state, sequence[1]).state
    assertTrue(state.currentRound!!.isCompleted)
    assertFalse(state.currentRound!!.hadIncorrectAttempt)
  }

  @Test
  fun outOfOrderTap_keepsProgressAndLeavesTheWordAvailable() {
    var state = session()
    val round = state.currentRound!!

    val wrong = MemorySpanSessionEngine.submitSelection(state, round.sequence[1])
    state = wrong.state

    assertFalse(wrong.isCorrect)
    assertTrue(state.currentRound!!.eliminatedOptionIds.isEmpty())
    round.sequence.forEach { state = MemorySpanSessionEngine.submitSelection(state, it).state }
    assertTrue(state.currentRound!!.isCompleted)
    assertTrue(state.currentRound!!.hadIncorrectAttempt)
  }

  @Test
  fun tappedDistractor_isEliminated() {
    // Round 2 of a 3-round session is the first one with a distractor.
    var state = completeRound(session(roundCount = 3))
    state = MemorySpanSessionEngine.advanceToNextRound(state)
    val round = state.currentRound!!
    val distractor = round.options.single { it !in round.sequence }

    state = MemorySpanSessionEngine.submitSelection(state, distractor).state

    assertEquals(setOf(distractor), state.currentRound!!.eliminatedOptionIds)
    assertTrue(MemorySpanSessionEngine.submitSelection(state, distractor).wasIgnored)
  }

  @Test
  fun repeatedErrors_shortenTheNextSequence() {
    var state = session(roundCount = 3)
    state = completeRound(state)
    state = MemorySpanSessionEngine.advanceToNextRound(state)
    val wrong = state.currentRound!!.sequence[1]
    repeat(DEFAULT_STEP_DOWN_ERROR_THRESHOLD) {
      state = MemorySpanSessionEngine.submitSelection(state, wrong).state
    }
    state = completeRound(state)
    val planned = state.rounds[2]

    state = MemorySpanSessionEngine.advanceToNextRound(state)

    val eased = state.currentRound!!
    assertTrue(eased.isStepDownApplied)
    assertEquals(MemorySpanStepType.TWO_ITEMS_WITH_DISTRACTOR, eased.stepType)
    assertEquals(planned.sequence.take(2), eased.sequence)
    assertEquals(3, eased.options.size)
    assertFalse(planned.sequence[2] in eased.options)
  }

  private fun session(roundCount: Int = DEFAULT_ROUND_COUNT): MemorySpanSessionState =
    MemorySpanSessionEngine.createSession(
      words = LexiconWordId.entries,
      random = Random(42),
      sessionConfig = SessionConfig(roundCount = roundCount),
    )

  private fun completeRound(state: MemorySpanSessionState): MemorySpanSessionState =
    state.currentRound!!.sequence.fold(state) { current, wordId ->
      MemorySpanSessionEngine.submitSelection(current, wordId).state
    }
}
