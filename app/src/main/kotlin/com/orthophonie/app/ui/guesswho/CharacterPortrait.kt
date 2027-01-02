package com.orthophonie.app.ui.guesswho

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import com.orthophonie.app.R
import com.orthophonie.app.domain.model.CharacterGender
import com.orthophonie.app.domain.model.GuessWhoCharacter
import com.orthophonie.app.domain.model.HairColor

/** Drawables stacked to paint a character's portrait, back to front. */
fun GuessWhoResourceMapper.portraitLayers(character: GuessWhoCharacter): List<PortraitLayer> {
  val resources = characterResources(character.id)
  val isLongHair = character.gender == CharacterGender.FEMININE
  val (hairBack, hairFront) =
    when (character.hairColor) {
      HairColor.BLOND -> {
        R.drawable.guess_who_hair_back_blond to
          if (isLongHair) R.drawable.guess_who_bangs_blond else R.drawable.guess_who_short_hair_blond
      }

      HairColor.BROWN -> {
        R.drawable.guess_who_hair_back_brown to
          if (isLongHair) R.drawable.guess_who_bangs_brown else R.drawable.guess_who_short_hair_brown
      }
    }
  return listOfNotNull(
    PortraitLayer(R.drawable.guess_who_background, resources.backgroundColorRes),
    PortraitLayer(hairBack).takeIf { isLongHair },
    PortraitLayer(R.drawable.guess_who_shirt, resources.shirtColorRes),
    PortraitLayer(R.drawable.guess_who_face),
    PortraitLayer(hairFront),
    PortraitLayer(R.drawable.guess_who_glasses).takeIf { character.hasGlasses },
    PortraitLayer(R.drawable.guess_who_hat).takeIf { character.hasHat },
  )
}

/** Decorative portrait: the character's name is always shown next to it. [modifier] must set the size. */
@Composable
fun CharacterPortrait(
  character: GuessWhoCharacter,
  modifier: Modifier = Modifier,
) {
  Box(modifier) {
    GuessWhoResourceMapper.portraitLayers(character).forEach { layer ->
      Image(
        painter = painterResource(layer.drawableRes),
        contentDescription = null,
        modifier = Modifier.matchParentSize(),
        colorFilter = layer.tintRes?.let { ColorFilter.tint(colorResource(it)) },
      )
    }
  }
}
