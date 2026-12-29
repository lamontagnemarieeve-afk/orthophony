package com.orthophonie.app

import android.content.Context
import com.orthophonie.app.data.evaluation.LocalEvaluationRepository
import com.orthophonie.app.data.evaluation.LocalEvaluationStore
import com.orthophonie.app.data.guesswho.BuiltInGuessWhoCatalog
import com.orthophonie.app.data.lexicon.BuiltInLexiconCatalog
import com.orthophonie.app.data.settings.LocalSessionSettingsRepository
import com.orthophonie.app.data.settings.LocalSessionSettingsStore
import com.orthophonie.app.domain.morphosyntax.MorphosyntaxLanguagePack
import com.orthophonie.app.domain.morphosyntax.MorphosyntaxLanguageRegistry
import com.orthophonie.app.domain.repository.EvaluationRepository
import com.orthophonie.app.domain.repository.GuessWhoCatalogRepository
import com.orthophonie.app.domain.repository.InMemoryEvaluationRepository
import com.orthophonie.app.domain.repository.InMemorySessionSettingsRepository
import com.orthophonie.app.domain.repository.LexiconCatalogRepository
import com.orthophonie.app.domain.repository.SessionSettingsRepository
import com.orthophonie.app.ui.audio.AndroidFrenchSpeechRecognizer
import com.orthophonie.app.ui.audio.AndroidFrenchTtsPrompter
import com.orthophonie.app.ui.audio.SpeechPrompter
import com.orthophonie.app.ui.audio.SpeechRecognizerClient
import java.util.Locale
import kotlin.random.Random

/**
 * Manual composition root container holding app repositories, language resolution,
 * scoped audio factories, and randomness so Composables never instantiate concrete dependencies.
 */
data class AppContainer(
  val lexiconCatalogRepository: LexiconCatalogRepository = BuiltInLexiconCatalog,
  val guessWhoCatalogRepository: GuessWhoCatalogRepository = BuiltInGuessWhoCatalog,
  val evaluationRepository: EvaluationRepository = InMemoryEvaluationRepository(),
  val sessionSettingsRepository: SessionSettingsRepository = InMemorySessionSettingsRepository(),
  val resolveMorphosyntaxLanguagePack: (languageTag: String) -> MorphosyntaxLanguagePack =
    MorphosyntaxLanguageRegistry::resolve,
  val speechPrompterFactory: (localeTag: String) -> SpeechPrompter,
  val speechRecognizerFactory: (languageCode: String, defaultLocale: String) -> SpeechRecognizerClient,
  val random: Random = Random.Default,
)

/**
 * Builds the production [AppContainer] backed by built-in catalogs, offline evaluation storage,
 * and Android speech services.
 */
fun createAppContainer(context: Context): AppContainer {
  val appContext = context.applicationContext
  val evaluationStore = LocalEvaluationStore(directoryProvider = { appContext.noBackupFilesDir })
  val sessionSettingsStore = LocalSessionSettingsStore(directoryProvider = { appContext.noBackupFilesDir })
  return AppContainer(
    evaluationRepository = LocalEvaluationRepository(store = evaluationStore),
    sessionSettingsRepository = LocalSessionSettingsRepository(store = sessionSettingsStore),
    speechPrompterFactory = { localeTag ->
      AndroidFrenchTtsPrompter(appContext, Locale.forLanguageTag(localeTag))
    },
    speechRecognizerFactory = { languageCode, defaultLocale ->
      AndroidFrenchSpeechRecognizer(
        context = appContext,
        languageCode = languageCode,
        defaultLocale = defaultLocale,
      )
    },
  )
}
