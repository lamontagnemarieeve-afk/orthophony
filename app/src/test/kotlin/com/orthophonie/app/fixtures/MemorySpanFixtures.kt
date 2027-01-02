package com.orthophonie.app.fixtures

import com.orthophonie.app.domain.model.MemorySpanSessionState
import com.orthophonie.app.domain.usecase.MemorySpanSessionEngine

internal fun completeCurrentRound(session: MemorySpanSessionState): MemorySpanSessionState =
  session.currentRound!!.sequence.fold(session) { current, wordId ->
    MemorySpanSessionEngine.submitSelection(current, wordId).state
  }
