package com.orthophonie.app.domain.usecase

import com.orthophonie.app.domain.model.CharacterLooks
import com.orthophonie.app.domain.model.GlassesStyle
import com.orthophonie.app.domain.model.GuessWhoCharacter
import com.orthophonie.app.domain.model.GuessWhoCharacterId
import com.orthophonie.app.domain.model.HairStyle
import com.orthophonie.app.domain.model.HatStyle
import kotlin.random.Random

/**
 * Picks one session's looks for the whole cast, independently of rounds, targets and accuracy (ADR 0010).
 * Call after the rounds are built so that a seeded [random] still produces the same rounds.
 */
fun pickLooks(
  characters: List<GuessWhoCharacter>,
  random: Random,
): Map<GuessWhoCharacterId, CharacterLooks> =
  characters.associate { character ->
    character.id to
      CharacterLooks(
        hair = HairStyle.entries.random(random),
        glasses = GlassesStyle.entries.random(random),
        hat = HatStyle.entries.random(random),
      )
  }
