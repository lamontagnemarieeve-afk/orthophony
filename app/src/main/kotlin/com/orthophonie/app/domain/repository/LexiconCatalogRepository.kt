package com.orthophonie.app.domain.repository

import com.orthophonie.app.domain.model.LexiconTheme
import com.orthophonie.app.domain.model.LexiconThemeId

/**
 * Provides offline-first vocabulary themes and items for `pillar.lexicon`.
 */
interface LexiconCatalogRepository {
  fun getThemes(): List<LexiconTheme>

  fun getTheme(themeId: LexiconThemeId): LexiconTheme?
}
