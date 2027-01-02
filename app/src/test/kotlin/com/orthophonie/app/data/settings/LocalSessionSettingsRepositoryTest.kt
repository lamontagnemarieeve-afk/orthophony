package com.orthophonie.app.data.settings

import com.orthophonie.app.domain.usecase.DEFAULT_ROUND_COUNT
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class LocalSessionSettingsRepositoryTest {
  @get:Rule
  val settingsFolder: TemporaryFolder = TemporaryFolder()

  @Test
  fun `Given no saved setting, When the session settings are opened, Then the default round count is shown`() {
    // Arrange
    val settingsStore: LocalSessionSettingsStore = aSettingsStore()

    // Act
    val settingsRepository: LocalSessionSettingsRepository = aSettingsRepository(settingsStore)

    // Assert
    settingsRepository.roundCount.value shouldBe DEFAULT_ROUND_COUNT
  }

  @Test
  fun `Given the default round count, When 3 rounds are chosen, Then 3 rounds are shown`(): Unit =
    runBlocking {
      // Arrange
      val settingsRepository: LocalSessionSettingsRepository = aSettingsRepository()

      // Act
      settingsRepository.setRoundCount(3)

      // Assert
      settingsRepository.roundCount.value shouldBe 3
    }

  @Test
  fun `Given 3 rounds chosen earlier, When the settings are reloaded, Then 3 rounds are shown`(): Unit =
    runBlocking {
      // Arrange
      aSettingsRepository().setRoundCount(3)
      val reloadedRepository: LocalSessionSettingsRepository = aSettingsRepository()

      // Act
      reloadedRepository.load()

      // Assert
      reloadedRepository.roundCount.value shouldBe 3
    }

  @Test
  fun `Given a choice made before loading, When the saved settings load, Then the choice is kept`(): Unit =
    runBlocking {
      // Arrange
      val settingsStore: LocalSessionSettingsStore = aSettingsStore()
      settingsStore.saveRoundCount(6)
      val settingsRepository: LocalSessionSettingsRepository = aSettingsRepository(settingsStore)
      settingsRepository.setRoundCount(4)

      // Act
      settingsRepository.load()

      // Assert
      settingsRepository.roundCount.value shouldBe 4
    }

  @Test
  fun `Given the session settings, When an unsupported round count is chosen, Then it is rejected`(): Unit =
    runBlocking {
      // Arrange
      val settingsRepository: LocalSessionSettingsRepository = aSettingsRepository()

      // Act and Assert
      shouldThrow<IllegalArgumentException> { settingsRepository.setRoundCount(2) }
    }

  private fun aSettingsStore(): LocalSessionSettingsStore =
    LocalSessionSettingsStore(directoryProvider = { settingsFolder.root })

  private fun aSettingsRepository(
    settingsStore: LocalSessionSettingsStore = aSettingsStore(),
  ): LocalSessionSettingsRepository =
    LocalSessionSettingsRepository(store = settingsStore, ioDispatcher = Dispatchers.Unconfined)
}
