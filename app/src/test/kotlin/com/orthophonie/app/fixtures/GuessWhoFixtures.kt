package com.orthophonie.app.fixtures

import com.orthophonie.app.data.guesswho.BuiltInGuessWhoCatalog
import com.orthophonie.app.domain.model.CharacterGender
import com.orthophonie.app.domain.model.DescriptionCheckResult
import com.orthophonie.app.domain.model.DescriptionTileId
import com.orthophonie.app.domain.model.GuessWhoCharacter
import com.orthophonie.app.domain.model.GuessWhoCharacterId
import com.orthophonie.app.domain.model.GuessWhoDescribeRound
import com.orthophonie.app.domain.model.GuessWhoDescribeSessionState
import com.orthophonie.app.domain.model.GuessWhoRound
import com.orthophonie.app.domain.model.GuessWhoSessionState
import com.orthophonie.app.domain.model.HairColor
import com.orthophonie.app.domain.usecase.GuessWhoDescribeEngine
import com.orthophonie.app.domain.usecase.GuessWhoSessionEngine

internal fun aGuessWhoCharacter(characterId: GuessWhoCharacterId): GuessWhoCharacter =
  BuiltInGuessWhoCatalog.getCharacters().first { it.id == characterId }

/**
 * Emma (F, blond, glasses), Jade (F, blond), Claire (F, brown, glasses, hat) and Noah (M, brown, glasses).
 */
internal fun aBoardOfEmmaJadeClaireAndNoah(): List<GuessWhoCharacter> =
  listOf(
    aGuessWhoCharacter(GuessWhoCharacterId.EMMA),
    aGuessWhoCharacter(GuessWhoCharacterId.JADE),
    aGuessWhoCharacter(GuessWhoCharacterId.CLAIRE),
    aGuessWhoCharacter(GuessWhoCharacterId.NOAH),
  )

/** The full tile description of [target], checked to single it out among [candidates]. */
internal fun uniqueDescriptionFor(
  target: GuessWhoCharacter,
  candidates: List<GuessWhoCharacter>,
): List<DescriptionTileId> {
  val subject: DescriptionTileId =
    if (target.gender == CharacterGender.MASCULINE) {
      DescriptionTileId.SUBJECT_HE
    } else {
      DescriptionTileId.SUBJECT_SHE
    }
  val hair: DescriptionTileId =
    if (target.hairColor == HairColor.BLOND) {
      DescriptionTileId.TRAIT_BLOND_HAIR
    } else {
      DescriptionTileId.TRAIT_BROWN_HAIR
    }
  val tiles: MutableList<DescriptionTileId> =
    mutableListOf(
      subject,
      DescriptionTileId.VERB_HAS,
      hair,
      if (target.hasGlasses) DescriptionTileId.CONNECTOR_AND else DescriptionTileId.TRAIT_NO_GLASSES,
    )
  if (target.hasGlasses) tiles += DescriptionTileId.TRAIT_GLASSES
  tiles +=
    if (target.hasHat) {
      listOf(DescriptionTileId.CONNECTOR_AND, DescriptionTileId.TRAIT_HAT)
    } else {
      listOf(DescriptionTileId.TRAIT_NO_HAT)
    }
  check(GuessWhoDescribeEngine.evaluateTiles(tiles, target, candidates) is DescriptionCheckResult.UniqueMatch)
  return tiles
}

internal fun appendTiles(
  session: GuessWhoDescribeSessionState,
  tiles: List<DescriptionTileId>,
): GuessWhoDescribeSessionState = tiles.fold(session, GuessWhoDescribeEngine::appendTile)

internal fun completeCurrentRound(session: GuessWhoDescribeSessionState): GuessWhoDescribeSessionState {
  val emptied: GuessWhoDescribeSessionState = GuessWhoDescribeEngine.clearTiles(session)
  val round: GuessWhoDescribeRound = emptied.currentRound!!
  val described: GuessWhoDescribeSessionState =
    appendTiles(emptied, uniqueDescriptionFor(round.targetCharacter, round.candidates))
  return GuessWhoDescribeEngine.submitDescription(described).state
}

internal fun completeCurrentRound(session: GuessWhoSessionState): GuessWhoSessionState {
  val targetId: GuessWhoCharacterId =
    session.currentRound!!
      .prompt.targetCharacter.id
  return GuessWhoSessionEngine.submitAnswer(session, targetId).state
}

internal fun answerCurrentRoundWrongly(session: GuessWhoSessionState): GuessWhoSessionState {
  val round: GuessWhoRound = session.currentRound!!
  val wrongChoice: GuessWhoCharacter =
    round.options.first { it.id != round.prompt.targetCharacter.id && it.id !in round.eliminatedCharacterIds }
  return GuessWhoSessionEngine.submitAnswer(session, wrongChoice.id).state
}
