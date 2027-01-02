package com.orthophonie.app.data.settings

import com.orthophonie.app.domain.usecase.DEFAULT_ROUND_COUNT
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class LocalSessionSettingsStoreTest {
  @get:Rule
  val settingsFolder: TemporaryFolder = TemporaryFolder()

  @Test
  fun `Given no settings file, When the round count is loaded, Then the default is used`() {
    // Arrange
    val settingsStore: LocalSessionSettingsStore = aSettingsStore()

    // Act
    val loadedRoundCount: Int = settingsStore.loadRoundCount()

    // Assert
    loadedRoundCount shouldBe DEFAULT_ROUND_COUNT
  }

  @Test
  fun `Given each round count preset, When saved and reloaded, Then the same count comes back`() {
    listOf(3, 4, 6).forEach { presetRoundCount: Int ->
      // Arrange
      aSettingsStore().saveRoundCount(presetRoundCount)

      // Act
      val reloadedRoundCount: Int = aSettingsStore().loadRoundCount()

      // Assert
      reloadedRoundCount shouldBe presetRoundCount
    }
  }

  @Test
  fun `Given a corrupt or unsupported saved value, When loaded, Then the default is used`() {
    listOf("abc", "0", "5", "99", "").forEach { savedText: String ->
      // Arrange
      givenSettingsFileContaining(savedText)

      // Act
      val loadedRoundCount: Int = aSettingsStore().loadRoundCount()

      // Assert
      withClue("saved text '$savedText'") { loadedRoundCount shouldBe DEFAULT_ROUND_COUNT }
    }
  }

  @Test
  fun `Given the settings store, When an unsupported round count is saved, Then it is rejected`() {
    // Arrange
    val settingsStore: LocalSessionSettingsStore = aSettingsStore()

    // Act and Assert
    shouldThrow<IllegalArgumentException> { settingsStore.saveRoundCount(5) }
  }

  private fun aSettingsStore(): LocalSessionSettingsStore =
    LocalSessionSettingsStore(directoryProvider = { settingsFolder.root })

  private fun givenSettingsFileContaining(savedText: String) {
    val settingsFile: File = File(settingsFolder.root, LocalSessionSettingsStore.DEFAULT_FILE_NAME)
    settingsFile.writeText(savedText, Charsets.UTF_8)
  }
}
