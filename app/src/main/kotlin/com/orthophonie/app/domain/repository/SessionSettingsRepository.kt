package com.orthophonie.app.domain.repository

import com.orthophonie.app.domain.usecase.AVAILABLE_ROUND_COUNTS
import com.orthophonie.app.domain.usecase.DEFAULT_ROUND_COUNT
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Local, offline-only repository holding caregiver/clinician-configured session settings.
 */
interface SessionSettingsRepository {
  val roundCount: StateFlow<Int>

  suspend fun load()

  suspend fun setRoundCount(roundCount: Int)
}

/**
 * Lightweight in-memory implementation used for previews and unit/UI test defaults.
 */
class InMemorySessionSettingsRepository(
  initialRoundCount: Int = DEFAULT_ROUND_COUNT,
) : SessionSettingsRepository {
  private val mutableRoundCount = MutableStateFlow(initialRoundCount.validatedRoundCount())
  override val roundCount: StateFlow<Int> = mutableRoundCount.asStateFlow()

  override suspend fun load() = Unit

  override suspend fun setRoundCount(roundCount: Int) {
    mutableRoundCount.value = roundCount.validatedRoundCount()
  }
}

internal fun Int.validatedRoundCount(): Int {
  require(this in AVAILABLE_ROUND_COUNTS) {
    "roundCount must be one of $AVAILABLE_ROUND_COUNTS, found $this."
  }
  return this
}
