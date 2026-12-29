package com.orthophonie.app.data.settings

import com.orthophonie.app.domain.repository.SessionSettingsRepository
import com.orthophonie.app.domain.repository.validatedRoundCount
import com.orthophonie.app.domain.usecase.DEFAULT_ROUND_COUNT
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Offline-first [SessionSettingsRepository] backed by [LocalSessionSettingsStore].
 * All file I/O runs on [ioDispatcher] and is serialized with a [Mutex] to prevent race conditions.
 */
class LocalSessionSettingsRepository(
  private val store: LocalSessionSettingsStore,
  private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : SessionSettingsRepository {
  private val mutex = Mutex()
  private var isLoaded = false

  private val mutableRoundCount = MutableStateFlow(DEFAULT_ROUND_COUNT)
  override val roundCount: StateFlow<Int> = mutableRoundCount.asStateFlow()

  override suspend fun load() {
    mutex.withLock {
      if (isLoaded) return
      val persisted = withContext(ioDispatcher) { store.loadRoundCount() }
      mutableRoundCount.value = persisted
      isLoaded = true
    }
  }

  override suspend fun setRoundCount(roundCount: Int) {
    val valid = roundCount.validatedRoundCount()
    mutex.withLock {
      withContext(ioDispatcher) { store.saveRoundCount(valid) }
      mutableRoundCount.value = valid
      isLoaded = true
    }
  }
}
