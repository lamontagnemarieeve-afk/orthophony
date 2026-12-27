package com.orthophonie.app.data.evaluation

import com.orthophonie.app.domain.model.EvaluationRecord
import com.orthophonie.app.domain.model.PillarId
import com.orthophonie.app.domain.repository.EvaluationRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Offline-first [EvaluationRepository] backed by [LocalEvaluationStore].
 * All file I/O runs on [ioDispatcher] and is serialized with a [Mutex] to prevent race conditions.
 */
class LocalEvaluationRepository(
  private val store: LocalEvaluationStore,
  private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
  private val clockMs: () -> Long = System::currentTimeMillis,
) : EvaluationRepository {
  private val mutex = Mutex()
  private var isLoaded = false

  private val mutableRecords = MutableStateFlow<List<EvaluationRecord>>(emptyList())
  override val records: StateFlow<List<EvaluationRecord>> = mutableRecords.asStateFlow()

  override suspend fun load() {
    mutex.withLock {
      if (isLoaded) return
      val persisted = withContext(ioDispatcher) { store.loadAll() }
      mutableRecords.value = persisted
      isLoaded = true
    }
  }

  override suspend fun recordRound(
    pillarId: PillarId,
    firstTrySuccess: Boolean,
  ) {
    val entry =
      EvaluationRecord(
        pillarId = pillarId,
        firstTrySuccess = firstTrySuccess,
        timestampMs = clockMs(),
      )
    mutex.withLock {
      if (!isLoaded) {
        mutableRecords.value = withContext(ioDispatcher) { store.loadAll() }
        isLoaded = true
      }
      withContext(ioDispatcher) { store.append(entry) }
      mutableRecords.value = mutableRecords.value + entry
    }
  }

  override suspend fun reset() {
    mutex.withLock {
      withContext(ioDispatcher) { store.clear() }
      mutableRecords.value = emptyList()
      isLoaded = true
    }
  }
}
