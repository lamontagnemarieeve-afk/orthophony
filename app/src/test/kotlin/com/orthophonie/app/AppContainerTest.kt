package com.orthophonie.app

import com.orthophonie.app.domain.model.GuessWhoCharacter
import com.orthophonie.app.domain.model.LexiconTheme
import com.orthophonie.app.domain.model.LexiconThemeId
import com.orthophonie.app.domain.morphosyntax.EnglishMorphosyntaxPack
import com.orthophonie.app.domain.morphosyntax.FrenchMorphosyntaxPack
import com.orthophonie.app.domain.repository.GuessWhoCatalogRepository
import com.orthophonie.app.domain.repository.InMemorySessionSettingsRepository
import com.orthophonie.app.domain.repository.LexiconCatalogRepository
import com.orthophonie.app.ui.audio.NoOpSpeechPrompter
import com.orthophonie.app.ui.audio.NoOpSpeechRecognizerClient
import com.orthophonie.app.ui.audio.SpeechPrompter
import com.orthophonie.app.ui.audio.SpeechRecognizerClient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class AppContainerTest {
  @Test
  fun defaultContainer_exposesBuiltInCatalogsAndResolvesLanguagePack() {
    val container =
      AppContainer(
        speechPrompterFactory = { NoOpSpeechPrompter },
        speechRecognizerFactory = { _, _ -> NoOpSpeechRecognizerClient },
      )

    assertTrue(container.lexiconCatalogRepository.getThemes().isNotEmpty())
    assertTrue(container.guessWhoCatalogRepository.getCharacters().isNotEmpty())
    assertEquals(FrenchMorphosyntaxPack.languageCode, container.resolveMorphosyntaxLanguagePack("fr").languageCode)
    assertEquals(EnglishMorphosyntaxPack.languageCode, container.resolveMorphosyntaxLanguagePack("en").languageCode)
  }

  @Test
  fun copy_allowsSwappingFakesForRepositoriesAndAudioFactories() {
    val fakeLexiconRepo =
      object : LexiconCatalogRepository {
        override fun getThemes(): List<LexiconTheme> = emptyList()

        override fun getTheme(themeId: LexiconThemeId): LexiconTheme? = null
      }
    val fakeGuessWhoRepo =
      object : GuessWhoCatalogRepository {
        override fun getCharacters(): List<GuessWhoCharacter> = emptyList()
      }
    val fakePrompter: SpeechPrompter = NoOpSpeechPrompter
    val fakeRecognizer: SpeechRecognizerClient = NoOpSpeechRecognizerClient

    val base =
      AppContainer(
        speechPrompterFactory = { fakePrompter },
        speechRecognizerFactory = { _, _ -> fakeRecognizer },
      )
    var capturedPrompterLocale: String? = null
    var capturedRecognizerArgs: Pair<String, String>? = null

    val fakeSettingsRepo = InMemorySessionSettingsRepository(initialRoundCount = 3)
    val fakeContainer =
      base.copy(
        lexiconCatalogRepository = fakeLexiconRepo,
        guessWhoCatalogRepository = fakeGuessWhoRepo,
        sessionSettingsRepository = fakeSettingsRepo,
        speechPrompterFactory = { localeTag ->
          capturedPrompterLocale = localeTag
          fakePrompter
        },
        speechRecognizerFactory = { languageCode, defaultLocale ->
          capturedRecognizerArgs = languageCode to defaultLocale
          fakeRecognizer
        },
      )

    assertSame(fakeLexiconRepo, fakeContainer.lexiconCatalogRepository)
    assertSame(fakeGuessWhoRepo, fakeContainer.guessWhoCatalogRepository)
    assertSame(fakeSettingsRepo, fakeContainer.sessionSettingsRepository)
    assertSame(fakePrompter, fakeContainer.speechPrompterFactory("fr-FR"))
    assertEquals("fr-FR", capturedPrompterLocale)
    assertSame(fakeRecognizer, fakeContainer.speechRecognizerFactory("fr", "fr-FR"))
    assertEquals("fr" to "fr-FR", capturedRecognizerArgs)
  }
}
