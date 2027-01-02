package com.orthophonie.app.ui.audio

import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import org.junit.Test

class FrenchSpeechRecognizerTest {
  @Test
  fun `Given mixed language packs, When French ones are filtered, Then only French tags remain in order`() {
    // Arrange
    val installedLocales: List<String> = listOf("en-US", "fr-CA", "es-ES", "fr_FR", "fr", "fra-FR")

    // Act
    val frenchLocales: List<String> = filterFrenchLocales(installedLocales)

    // Assert
    frenchLocales.shouldContainExactly("fr-CA", "fr_FR", "fr")
  }

  @Test
  fun `Given the device's French locale is installed, When French is selected, Then the device's locale wins`() {
    // Arrange
    val installedLocales: List<String> = listOf("fr-FR", "fr-CA")

    // Act
    val selectedLocale: String? = selectFrenchLocale(installedLocales, deviceLocaleTag = "fr-CA")

    // Assert
    selectedLocale shouldBe "fr-CA"
  }

  @Test
  fun `Given a non-French device and fr-FR installed, When French is selected, Then fr-FR is chosen`() {
    // Arrange
    val installedLocales: List<String> = listOf("fr-BE", "fr-FR")

    // Act
    val selectedLocale: String? = selectFrenchLocale(installedLocales, deviceLocaleTag = "en-US")

    // Assert
    selectedLocale shouldBe "fr-FR"
  }

  @Test
  fun `Given a non-French device without fr-FR, When French is selected, Then the first installed French is chosen`() {
    // Arrange
    val installedLocales: List<String> = listOf("en-US", "fr-CA")

    // Act
    val selectedLocale: String? = selectFrenchLocale(installedLocales, deviceLocaleTag = "en-US")

    // Assert
    selectedLocale shouldBe "fr-CA"
  }

  @Test
  fun `Given the device's French locale is missing, When French is selected, Then an installed French is chosen`() {
    // Arrange
    val installedLocales: List<String> = listOf("fr-CA")

    // Act
    val selectedLocale: String? = selectFrenchLocale(installedLocales, deviceLocaleTag = "fr-FR")

    // Assert
    selectedLocale shouldBe "fr-CA"
  }

  @Test
  fun `Given only other languages are installed, When French is selected, Then nothing is chosen`() {
    // Arrange
    val installedLocales: List<String> = listOf("en-US", "de-DE")

    // Act
    val selectedLocale: String? = selectFrenchLocale(installedLocales, deviceLocaleTag = "fr-FR")

    // Assert
    selectedLocale.shouldBeNull()
  }

  @Test
  fun `Given no language pack is installed, When French is selected, Then nothing is chosen`() {
    // Arrange
    val installedLocales: List<String> = emptyList()

    // Act
    val selectedLocale: String? = selectFrenchLocale(installedLocales, deviceLocaleTag = "fr-CA")

    // Assert
    selectedLocale.shouldBeNull()
  }

  @Test
  fun `Given mixed language packs, When English ones are filtered, Then only English tags remain`() {
    // Arrange
    val installedLocales: List<String> = someInstalledLocales()

    // Act
    val englishLocales: List<String> = filterLocalesForLanguage(installedLocales, "en")

    // Assert
    englishLocales.shouldContainExactly("en-GB", "en-US", "en")
  }

  @Test
  fun `Given device and preferred English are installed, When English is selected, Then the device's locale wins`() {
    // Arrange
    val installedLocales: List<String> = someInstalledLocales()

    // Act
    val selectedLocale: String? =
      selectLocaleForLanguage(
        installedLocales,
        languageCode = "en",
        preferredLocaleTag = "en-US",
        deviceLocaleTag = "en-GB",
      )

    // Assert
    selectedLocale shouldBe "en-GB"
  }

  @Test
  fun `Given a device in another language, When English is selected, Then the preferred locale is chosen`() {
    // Arrange
    val installedLocales: List<String> = someInstalledLocales()

    // Act
    val selectedLocale: String? =
      selectLocaleForLanguage(
        installedLocales,
        languageCode = "en",
        preferredLocaleTag = "en-US",
        deviceLocaleTag = "fr-FR",
      )

    // Assert
    selectedLocale shouldBe "en-US"
  }

  @Test
  fun `Given no German pack is installed, When German is selected, Then nothing is chosen`() {
    // Arrange
    val installedLocales: List<String> = someInstalledLocales()

    // Act
    val selectedLocale: String? =
      selectLocaleForLanguage(installedLocales, languageCode = "de", preferredLocaleTag = "de-DE")

    // Assert
    selectedLocale.shouldBeNull()
  }

  private fun someInstalledLocales(): List<String> = listOf("fr-FR", "en-GB", "en-US", "es-ES", "en")
}
