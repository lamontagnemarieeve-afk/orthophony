package com.orthophonie.app.domain.repository

import com.orthophonie.app.domain.model.GuessWhoCharacter

/**
 * Provides characters for the receptive "Who is it?" (*Qui est-ce ?*) morphosyntax exercise.
 */
interface GuessWhoCatalogRepository {
  fun getCharacters(): List<GuessWhoCharacter>
}
