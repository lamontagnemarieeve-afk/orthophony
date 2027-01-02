package com.orthophonie.app

import com.orthophonie.app.domain.model.GuessWhoCharacter
import com.orthophonie.app.domain.model.LexiconTheme
import com.orthophonie.app.domain.morphosyntax.EnglishMorphosyntaxPack
import com.orthophonie.app.domain.morphosyntax.FrenchMorphosyntaxPack
import com.orthophonie.app.domain.morphosyntax.MorphosyntaxLanguagePack
import com.orthophonie.app.domain.repository.GuessWhoCatalogRepository
import com.orthophonie.app.domain.repository.LexiconCatalogRepository
import com.orthophonie.app.domain.repository.SessionSettingsRepository
import com.orthophonie.app.ui.audio.SpeechPrompter
import com.orthophonie.app.ui.audio.SpeechRecognizerClient
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeSameInstanceAs
import io.mockk.every
import io.mockk.mockk
import org.junit.Test

class AppContainerTest {
  @Test
  fun `Given a default container, When lexicon themes are read, Then built-in themes are available`() {
    // Arrange
    val container: AppContainer = aContainer()

    // Act
    val themes: List<LexiconTheme> = container.lexiconCatalogRepository.getThemes()

    // Assert
    themes.shouldNotBeEmpty()
  }

  @Test
  fun `Given a default container, When Guess Who characters are read, Then built-in characters are available`() {
    // Arrange
    val container: AppContainer = aContainer()

    // Act
    val characters: List<GuessWhoCharacter> = container.guessWhoCatalogRepository.getCharacters()

    // Assert
    characters.shouldNotBeEmpty()
  }

  @Test
  fun `Given a default container, When French is resolved, Then the French morphosyntax pack is used`() {
    // Arrange
    val container: AppContainer = aContainer()

    // Act
    val languagePack: MorphosyntaxLanguagePack = container.resolveMorphosyntaxLanguagePack("fr")

    // Assert
    languagePack.languageCode shouldBe FrenchMorphosyntaxPack.languageCode
  }

  @Test
  fun `Given a default container, When English is resolved, Then the English morphosyntax pack is used`() {
    // Arrange
    val container: AppContainer = aContainer()

    // Act
    val languagePack: MorphosyntaxLanguagePack = container.resolveMorphosyntaxLanguagePack("en")

    // Assert
    languagePack.languageCode shouldBe EnglishMorphosyntaxPack.languageCode
  }

  @Test
  fun `Given another lexicon catalog, When the container is copied with it, Then the copy exposes it`() {
    // Arrange
    val container: AppContainer = aContainer()
    val lexiconCatalogRepository: LexiconCatalogRepository = mockk()

    // Act
    val copiedContainer: AppContainer = container.copy(lexiconCatalogRepository = lexiconCatalogRepository)

    // Assert
    copiedContainer.lexiconCatalogRepository shouldBeSameInstanceAs lexiconCatalogRepository
  }

  @Test
  fun `Given another Guess Who catalog, When the container is copied with it, Then the copy exposes it`() {
    // Arrange
    val container: AppContainer = aContainer()
    val guessWhoCatalogRepository: GuessWhoCatalogRepository = mockk()

    // Act
    val copiedContainer: AppContainer = container.copy(guessWhoCatalogRepository = guessWhoCatalogRepository)

    // Assert
    copiedContainer.guessWhoCatalogRepository shouldBeSameInstanceAs guessWhoCatalogRepository
  }

  @Test
  fun `Given other session settings, When the container is copied with them, Then the copy exposes them`() {
    // Arrange
    val container: AppContainer = aContainer()
    val sessionSettingsRepository: SessionSettingsRepository = mockk()

    // Act
    val copiedContainer: AppContainer = container.copy(sessionSettingsRepository = sessionSettingsRepository)

    // Assert
    copiedContainer.sessionSettingsRepository shouldBeSameInstanceAs sessionSettingsRepository
  }

  @Test
  fun `Given a swapped prompter factory, When a French prompter is requested, Then it receives the locale`() {
    // Arrange
    val speechPrompter: SpeechPrompter = mockk()
    val speechPrompterFactory: (String) -> SpeechPrompter = givenPrompterFor("fr-FR", speechPrompter)
    val copiedContainer: AppContainer = aContainer().copy(speechPrompterFactory = speechPrompterFactory)

    // Act
    val requestedPrompter: SpeechPrompter = copiedContainer.speechPrompterFactory("fr-FR")

    // Assert
    requestedPrompter shouldBeSameInstanceAs speechPrompter
  }

  @Test
  fun `Given a swapped recognizer factory, When a French recognizer is requested, Then it receives both codes`() {
    // Arrange
    val speechRecognizer: SpeechRecognizerClient = mockk()
    val speechRecognizerFactory: (String, String) -> SpeechRecognizerClient =
      givenRecognizerFor("fr", "fr-FR", speechRecognizer)
    val copiedContainer: AppContainer = aContainer().copy(speechRecognizerFactory = speechRecognizerFactory)

    // Act
    val requestedRecognizer: SpeechRecognizerClient = copiedContainer.speechRecognizerFactory("fr", "fr-FR")

    // Assert
    requestedRecognizer shouldBeSameInstanceAs speechRecognizer
  }

  private fun aContainer(): AppContainer =
    AppContainer(
      speechPrompterFactory = { mockk() },
      speechRecognizerFactory = { _, _ -> mockk() },
    )

  private fun givenPrompterFor(
    localeTag: String,
    speechPrompter: SpeechPrompter,
  ): (String) -> SpeechPrompter = mockk { every { this@mockk.invoke(localeTag) } returns speechPrompter }

  private fun givenRecognizerFor(
    languageCode: String,
    defaultLocale: String,
    speechRecognizer: SpeechRecognizerClient,
  ): (String, String) -> SpeechRecognizerClient =
    mockk { every { this@mockk.invoke(languageCode, defaultLocale) } returns speechRecognizer }
}
