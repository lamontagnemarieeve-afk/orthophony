package com.orthophonie.app.ui.audio

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FrenchSpeechRecognizerTest {
  @Test
  fun filterFrenchLocales_keepsOnlyFrenchTags() {
    val result = filterFrenchLocales(listOf("en-US", "fr-CA", "es-ES", "fr_FR", "fr", "fra-FR"))
    assertEquals(listOf("fr-CA", "fr_FR", "fr"), result)
  }

  @Test
  fun selectFrenchLocale_prefersMatchingDeviceFrenchLocale() {
    val selected = selectFrenchLocale(listOf("fr-FR", "fr-CA"), deviceLocaleTag = "fr-CA")
    assertEquals("fr-CA", selected)
  }

  @Test
  fun selectFrenchLocale_fallsBackToFrFrThenFirstInstalledFrench() {
    assertEquals("fr-FR", selectFrenchLocale(listOf("fr-BE", "fr-FR"), deviceLocaleTag = "en-US"))
    assertEquals("fr-CA", selectFrenchLocale(listOf("en-US", "fr-CA"), deviceLocaleTag = "en-US"))
    assertEquals("fr-CA", selectFrenchLocale(listOf("fr-CA"), deviceLocaleTag = "fr-FR"))
  }

  @Test
  fun selectFrenchLocale_returnsNullWhenNoFrenchPackAvailable() {
    assertNull(selectFrenchLocale(listOf("en-US", "de-DE"), deviceLocaleTag = "fr-FR"))
    assertNull(selectFrenchLocale(emptyList(), deviceLocaleTag = "fr-CA"))
  }

  @Test
  fun filterAndSelectLocaleForLanguage_supportsOtherLanguages() {
    val locales = listOf("fr-FR", "en-GB", "en-US", "es-ES", "en")
    assertEquals(listOf("en-GB", "en-US", "en"), filterLocalesForLanguage(locales, "en"))
    assertEquals(
      "en-GB",
      selectLocaleForLanguage(locales, languageCode = "en", preferredLocaleTag = "en-US", deviceLocaleTag = "en-GB"),
    )
    assertEquals(
      "en-US",
      selectLocaleForLanguage(locales, languageCode = "en", preferredLocaleTag = "en-US", deviceLocaleTag = "fr-FR"),
    )
    assertNull(selectLocaleForLanguage(locales, languageCode = "de", preferredLocaleTag = "de-DE"))
  }
}
