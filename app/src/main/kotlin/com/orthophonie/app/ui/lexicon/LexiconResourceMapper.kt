package com.orthophonie.app.ui.lexicon

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.orthophonie.app.R
import com.orthophonie.app.domain.model.LexiconStepType
import com.orthophonie.app.domain.model.LexiconThemeId
import com.orthophonie.app.domain.model.LexiconWordId

data class LexiconThemeResources(
  @param:StringRes val titleRes: Int,
  @param:StringRes val descriptionRes: Int,
)

data class LexiconWordResources(
  @param:StringRes val labelRes: Int,
  @param:DrawableRes val illustrationRes: Int,
  @param:DrawableRes val alternateIllustrationRes: Int,
) {
  @DrawableRes
  fun illustration(alternate: Boolean): Int = if (alternate) alternateIllustrationRes else illustrationRes
}

/**
 * Maps language-neutral domain identifiers to localized French string resources and drawables.
 */
object LexiconResourceMapper {
  fun themeResources(themeId: LexiconThemeId): LexiconThemeResources =
    when (themeId) {
      LexiconThemeId.HYGIENE -> {
        LexiconThemeResources(
          titleRes = R.string.lexicon_theme_hygiene_title,
          descriptionRes = R.string.lexicon_theme_hygiene_desc,
        )
      }

      LexiconThemeId.ANIMALS -> {
        LexiconThemeResources(
          titleRes = R.string.lexicon_theme_animals_title,
          descriptionRes = R.string.lexicon_theme_animals_desc,
        )
      }
    }

  // A table rather than a `when`, which outgrew detekt's limits; LexiconResourceMapperTest covers every word.
  private val words: Map<LexiconWordId, LexiconWordResources> =
    mapOf(
      LexiconWordId.TOOTHBRUSH to
        LexiconWordResources(
          R.string.lexicon_word_toothbrush,
          R.drawable.lexicon_toothbrush,
          R.drawable.lexicon_toothbrush_alt,
        ),
      LexiconWordId.SOAP to
        LexiconWordResources(R.string.lexicon_word_soap, R.drawable.lexicon_soap, R.drawable.lexicon_soap_alt),
      LexiconWordId.TOWEL to
        LexiconWordResources(R.string.lexicon_word_towel, R.drawable.lexicon_towel, R.drawable.lexicon_towel_alt),
      LexiconWordId.WATER to
        LexiconWordResources(R.string.lexicon_word_water, R.drawable.lexicon_water, R.drawable.lexicon_water_alt),
      LexiconWordId.BATH to
        LexiconWordResources(R.string.lexicon_word_bath, R.drawable.lexicon_bath, R.drawable.lexicon_bath_alt),
      LexiconWordId.COMB to
        LexiconWordResources(R.string.lexicon_word_comb, R.drawable.lexicon_comb, R.drawable.lexicon_comb_alt),
      LexiconWordId.CAT to
        LexiconWordResources(R.string.lexicon_word_cat, R.drawable.lexicon_cat, R.drawable.lexicon_cat_alt),
      LexiconWordId.DOG to
        LexiconWordResources(R.string.lexicon_word_dog, R.drawable.lexicon_dog, R.drawable.lexicon_dog_alt),
      LexiconWordId.BIRD to
        LexiconWordResources(R.string.lexicon_word_bird, R.drawable.lexicon_bird, R.drawable.lexicon_bird_alt),
      LexiconWordId.FISH to
        LexiconWordResources(R.string.lexicon_word_fish, R.drawable.lexicon_fish, R.drawable.lexicon_fish_alt),
      LexiconWordId.COW to
        LexiconWordResources(R.string.lexicon_word_cow, R.drawable.lexicon_cow, R.drawable.lexicon_cow_alt),
      LexiconWordId.RABBIT to
        LexiconWordResources(R.string.lexicon_word_rabbit, R.drawable.lexicon_rabbit, R.drawable.lexicon_rabbit_alt),
      LexiconWordId.ELEPHANT to
        LexiconWordResources(
          R.string.lexicon_word_elephant,
          R.drawable.lexicon_elephant,
          R.drawable.lexicon_elephant_alt,
        ),
      LexiconWordId.BUTTERFLY to
        LexiconWordResources(
          R.string.lexicon_word_butterfly,
          R.drawable.lexicon_butterfly,
          R.drawable.lexicon_butterfly_alt,
        ),
      LexiconWordId.KANGAROO to
        LexiconWordResources(
          R.string.lexicon_word_kangaroo,
          R.drawable.lexicon_kangaroo,
          R.drawable.lexicon_kangaroo_alt,
        ),
    )

  fun wordResources(wordId: LexiconWordId): LexiconWordResources = words.getValue(wordId)

  @StringRes
  fun instructionRes(stepType: LexiconStepType): Int =
    when (stepType) {
      LexiconStepType.MATCH_IDENTICAL -> {
        R.string.lexicon_step_match_instruction
      }

      LexiconStepType.SELECT_PICTURE_FROM_AUDIO_AND_WORD -> {
        R.string.lexicon_step_select_word_and_audio_instruction
      }

      LexiconStepType.SELECT_PICTURE_FROM_AUDIO -> {
        R.string.lexicon_step_select_audio_instruction
      }

      LexiconStepType.SELECT_WORD_FROM_PICTURE -> {
        R.string.lexicon_step_select_word_instruction
      }
    }
}
