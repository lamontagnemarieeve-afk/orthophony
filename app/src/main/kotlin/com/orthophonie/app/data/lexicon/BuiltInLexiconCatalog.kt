package com.orthophonie.app.data.lexicon

import com.orthophonie.app.domain.model.LexiconTheme
import com.orthophonie.app.domain.model.LexiconThemeId
import com.orthophonie.app.domain.model.LexiconWord
import com.orthophonie.app.domain.model.LexiconWordId
import com.orthophonie.app.domain.repository.LexiconCatalogRepository

/**
 * Offline-first built-in vocabulary catalog covering everyday hygiene routines and animals.
 */
object BuiltInLexiconCatalog : LexiconCatalogRepository {
  private val themes: List<LexiconTheme> =
    LexiconThemeId.entries.map { themeId ->
      LexiconTheme(
        id = themeId,
        words =
          LexiconWordId.entries
            .filter { it.themeId == themeId }
            .map { wordId -> LexiconWord(id = wordId, themeId = themeId) },
      )
    }

  override fun getThemes(): List<LexiconTheme> = themes

  override fun getTheme(themeId: LexiconThemeId): LexiconTheme? =
    themes.firstOrNull { it.id == themeId }
}
