package com.orthophonie.app.domain.morphosyntax

import java.util.Locale

/**
 * Built-in French (*fr*) morphosyntax pack preserving the original *Qui est-ce ?* rules.
 */
object FrenchMorphosyntaxPack : MorphosyntaxLanguagePack {
  override val languageCode: String = "fr"
  override val defaultSpeechLocale: String = "fr-FR"
  override val descriptionGrammar: DescriptionGrammar = SvoDescriptionGrammar()
  override val voiceTraitParser: VoiceTraitParser =
    RegexVoiceTraitParser(
      locale = Locale.FRENCH,
      masculineRegex = Regex("\\b(il|garcon|homme|monsieur|gars)\\b"),
      feminineRegex = Regex("\\b(elle|fille|femme|dame)\\b"),
      blondRegex = Regex("\\b(blond|blonde|blonds|blondes)\\b"),
      brownRegex = Regex("\\b(brun|brune|bruns|brunes|chatain|chatains|marron|fonce|fonces|foncee|foncees)\\b"),
      negatedGlassesRegex =
        Regex("""\b(?:sans|pas\s+de|pas\s+d'|ni\s+de|ni|aucun|aucune|aucunes)\s+(?:des?\s+|les?\s+)?lunettes?\b"""),
      positiveGlassesRegex = Regex("\\blunettes?\\b"),
      negatedHatRegex =
        Regex(
          """\b(?:sans|pas\s+de|pas\s+d'|ni\s+de|ni|aucun|aucune)\s+""" +
            """(?:un\s+|une\s+|des?\s+|le\s+|la\s+|les?\s+)?(?:chapeaux?|casquettes?|bonnets?)\b""",
        ),
      positiveHatRegex = Regex("\\b(?:chapeaux?|casquettes?|bonnets?)\\b"),
    )
}

/**
 * Built-in English (*en*) morphosyntax pack.
 */
object EnglishMorphosyntaxPack : MorphosyntaxLanguagePack {
  override val languageCode: String = "en"
  override val defaultSpeechLocale: String = "en-US"
  override val descriptionGrammar: DescriptionGrammar = SvoDescriptionGrammar()
  override val voiceTraitParser: VoiceTraitParser =
    RegexVoiceTraitParser(
      locale = Locale.ENGLISH,
      masculineRegex = Regex("\\b(he|boy|man|guy|him)\\b"),
      feminineRegex = Regex("\\b(she|girl|woman|lady|her)\\b"),
      blondRegex = Regex("\\b(blond|blonde|fair)\\b"),
      brownRegex = Regex("\\b(brown|brunette|dark)\\b"),
      negatedGlassesRegex =
        Regex(
          """\b(?:no|without|neither|nor|not\s+wearing|doesn't\s+wear|doesn't\s+have|don't\s+have)\s+""" +
            """(?:any\s+|a\s+|the\s+|pair\s+of\s+)?(?:glasses|spectacles|eyewear)\b""",
        ),
      positiveGlassesRegex = Regex("\\b(?:glasses|spectacles|eyewear)\\b"),
      negatedHatRegex =
        Regex(
          """\b(?:no|without|neither|nor|not\s+wearing|doesn't\s+wear|doesn't\s+have|don't\s+have)\s+""" +
            """(?:any\s+|a\s+|an\s+|the\s+)?(?:hats?|caps?|beanies?)\b""",
        ),
      positiveHatRegex = Regex("\\b(?:hats?|caps?|beanies?)\\b"),
    )
}
