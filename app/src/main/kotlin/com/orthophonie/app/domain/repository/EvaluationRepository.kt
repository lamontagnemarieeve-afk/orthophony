package com.orthophonie.app.domain.repository

import com.orthophonie.app.domain.model.EvaluationRecord
import com.orthophonie.app.domain.model.PillarId
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Local, offline-only repository holding round-level evaluation outcomes across clinical pillars.
 */
interface EvaluationRepository {
  val records: StateFlow<List<EvaluationRecord>>

  suspend fun load()

  suspend fun recordRound(
    pillarId: PillarId,
    firstTrySuccess: Boolean,
  )

  suspend fun reset()
}

/**
 * Lightweight in-memory implementation used for previews and unit/UI test defaults.
 */
class InMemoryEvaluationRepository(
  initialRecords: List<EvaluationRecord> = emptyList(),
  private val clockMs: () -> Long = System::currentTimeMillis,
) : EvaluationRepository {
  private val mutableRecords = MutableStateFlow(initialRecords)
  override val records: StateFlow<List<EvaluationRecord>> = mutableRecords.asStateFlow()

  override suspend fun load() = Unit

  override suspend fun recordRound(
    pillarId: PillarId,
    firstTrySuccess: Boolean,
  ) {
    val entry = EvaluationRecord(pillarId = pillarId, firstTrySuccess = firstTrySuccess, timestampMs = clockMs())
    mutableRecords.update { it + entry }
  }

  override suspend fun reset() {
    mutableRecords.value = emptyList()
  }
}
