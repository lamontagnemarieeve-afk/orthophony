package com.orthophonie.app.domain.morphosyntax

import com.orthophonie.app.domain.model.CharacterGender
import com.orthophonie.app.domain.model.DescriptionSyntaxIssue
import com.orthophonie.app.domain.model.DescriptionTileId
import com.orthophonie.app.domain.model.DescriptionTileRole
import com.orthophonie.app.domain.model.GuessWhoCharacter
import com.orthophonie.app.domain.model.HairColor

/**
 * Reusable [DescriptionGrammar] for Subject-Verb-Object (SVO) languages whose clause pattern is
 * `SUBJECT VERB POSITIVE_TRAIT (CONNECTOR POSITIVE_TRAIT | NEGATION_TRAIT)*`.
 *
 * Non-SVO languages implement [DescriptionGrammar] directly without modifying this class.
 */
open class SvoDescriptionGrammar(
  override val tileBankGroups: List<List<DescriptionTileId>> = DefaultTileBankGroups,
) : DescriptionGrammar {
  override fun validate(tiles: List<DescriptionTileId>): DescriptionGrammarResult {
    val headerIssue = validateHeader(tiles)
    if (headerIssue != null) {
      return DescriptionGrammarResult.SyntaxProblem(headerIssue)
    }

    val traits = mutableListOf(tiles[2])
    val issue =
      extractTraitsAfterHead(tiles, traits)
        ?: validateVerbTraitAndSemantics(verb = tiles[1], traits = traits)
    return if (issue != null) {
      DescriptionGrammarResult.SyntaxProblem(issue)
    } else {
      val expectedGender =
        if (tiles[0] == DescriptionTileId.SUBJECT_HE) CharacterGender.MASCULINE else CharacterGender.FEMININE
      DescriptionGrammarResult.Valid(gender = expectedGender, traits = traits.toSet())
    }
  }

  private fun validateHeader(tiles: List<DescriptionTileId>): DescriptionSyntaxIssue? =
    when {
      tiles.isEmpty() -> {
        DescriptionSyntaxIssue.MISSING_SUBJECT
      }

      tiles[0].role != DescriptionTileRole.SUBJECT -> {
        if (tiles.any { it.role == DescriptionTileRole.SUBJECT }) {
          DescriptionSyntaxIssue.WRONG_ORDER
        } else {
          DescriptionSyntaxIssue.MISSING_SUBJECT
        }
      }

      tiles.size == 1 -> {
        DescriptionSyntaxIssue.MISSING_VERB
      }

      tiles[1].role != DescriptionTileRole.VERB -> {
        if (tiles.drop(1).any { it.role == DescriptionTileRole.VERB }) {
          DescriptionSyntaxIssue.WRONG_ORDER
        } else {
          DescriptionSyntaxIssue.MISSING_VERB
        }
      }

      tiles.size == 2 -> {
        DescriptionSyntaxIssue.MISSING_TRAIT
      }

      tiles[2].role != DescriptionTileRole.POSITIVE_TRAIT -> {
        DescriptionSyntaxIssue.WRONG_ORDER
      }

      else -> {
        null
      }
    }

  override fun simplePositiveCluesFor(target: GuessWhoCharacter): List<List<DescriptionTileId>> {
    val subject =
      if (target.gender == CharacterGender.MASCULINE) {
        DescriptionTileId.SUBJECT_HE
      } else {
        DescriptionTileId.SUBJECT_SHE
      }
    val hairTile =
      if (target.hairColor == HairColor.BLOND) {
        DescriptionTileId.TRAIT_BLOND_HAIR
      } else {
        DescriptionTileId.TRAIT_BROWN_HAIR
      }
    return buildList {
      add(listOf(subject, DescriptionTileId.VERB_HAS, hairTile))
      if (target.hasGlasses) add(listOf(subject, DescriptionTileId.VERB_WEARS, DescriptionTileId.TRAIT_GLASSES))
      if (target.hasHat) add(listOf(subject, DescriptionTileId.VERB_WEARS, DescriptionTileId.TRAIT_HAT))
    }
  }

  private fun extractTraitsAfterHead(
    tiles: List<DescriptionTileId>,
    traits: MutableList<DescriptionTileId>,
  ): DescriptionSyntaxIssue? {
    var issue: DescriptionSyntaxIssue? = null
    var index = 3
    while (index < tiles.size && issue == null) {
      val token = tiles[index]
      when (token.role) {
        DescriptionTileRole.CONNECTOR -> {
          val next = tiles.getOrNull(index + 1)
          if (next == null) {
            issue = DescriptionSyntaxIssue.MISSING_TRAIT
          } else if (next.role != DescriptionTileRole.POSITIVE_TRAIT) {
            issue = DescriptionSyntaxIssue.WRONG_ORDER
          } else {
            traits += next
            index += 2
          }
        }

        DescriptionTileRole.NEGATION_TRAIT -> {
          traits += token
          index += 1
        }

        else -> {
          issue = DescriptionSyntaxIssue.WRONG_ORDER
        }
      }
    }
    return issue
  }

  companion object {
    val DefaultTileBankGroups: List<List<DescriptionTileId>> =
      listOf(
        listOf(DescriptionTileId.SUBJECT_HE, DescriptionTileId.SUBJECT_SHE),
        listOf(DescriptionTileId.VERB_HAS, DescriptionTileId.VERB_WEARS),
        listOf(
          DescriptionTileId.TRAIT_BLOND_HAIR,
          DescriptionTileId.TRAIT_BROWN_HAIR,
          DescriptionTileId.TRAIT_GLASSES,
          DescriptionTileId.TRAIT_HAT,
        ),
        listOf(DescriptionTileId.CONNECTOR_AND),
        listOf(DescriptionTileId.TRAIT_NO_GLASSES, DescriptionTileId.TRAIT_NO_HAT),
      )

    /** Shared verb/trait compatibility, duplicate, and contradiction checks. */
    fun validateVerbTraitAndSemantics(
      verb: DescriptionTileId,
      traits: List<DescriptionTileId>,
    ): DescriptionSyntaxIssue? {
      val traitSet = traits.toSet()
      val hasHairMismatch =
        verb == DescriptionTileId.VERB_WEARS &&
          (DescriptionTileId.TRAIT_BLOND_HAIR in traitSet || DescriptionTileId.TRAIT_BROWN_HAIR in traitSet)
      val hasContradiction =
        (DescriptionTileId.TRAIT_BLOND_HAIR in traitSet && DescriptionTileId.TRAIT_BROWN_HAIR in traitSet) ||
          (DescriptionTileId.TRAIT_GLASSES in traitSet && DescriptionTileId.TRAIT_NO_GLASSES in traitSet) ||
          (DescriptionTileId.TRAIT_HAT in traitSet && DescriptionTileId.TRAIT_NO_HAT in traitSet)
      return when {
        hasHairMismatch -> DescriptionSyntaxIssue.VERB_TRAIT_MISMATCH
        traits.size != traitSet.size -> DescriptionSyntaxIssue.DUPLICATE_TRAIT
        hasContradiction -> DescriptionSyntaxIssue.CONTRADICTION
        else -> null
      }
    }
  }
}
