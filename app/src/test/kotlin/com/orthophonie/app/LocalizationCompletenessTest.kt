package com.orthophonie.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element
import org.w3c.dom.Node
import org.xml.sax.InputSource
import java.io.File
import java.io.StringReader
import java.util.Properties
import javax.xml.XMLConstants
import javax.xml.parsers.DocumentBuilderFactory

/**
 * Verifies default-locale configuration and guards every future `values-<locale>` directory against
 * missing keys, extra keys, blank copy, duplicate names, and format-placeholder mismatches.
 */
class LocalizationCompletenessTest {
  @Test
  fun defaultLocaleConfig_matchesDefaultStringsXml() {
    val resDir = resolveResDir()
    val propsFile = File(resDir, "resources.properties")
    assertTrue("Missing ${propsFile.path}", propsFile.isFile)

    val props = Properties().apply { propsFile.inputStream().use(::load) }
    val configuredLocale = props.getProperty("unqualifiedResLocale")?.trim()
    assertFalse("resources.properties must set unqualifiedResLocale", configuredLocale.isNullOrEmpty())

    val defaultStringsFile = File(resDir, "values/strings.xml")
    assertTrue("Missing ${defaultStringsFile.path}", defaultStringsFile.isFile)
    val toolsLocale = readToolsLocale(defaultStringsFile.readText())
    assertEquals(
      "resources.properties unqualifiedResLocale must match tools:locale in values/strings.xml",
      configuredLocale,
      toolsLocale,
    )
  }

  @Test
  fun allResourceStringsAndTranslations_areCompleteAndConsistent() {
    val resDir = resolveResDir()
    val defaultDir = File(resDir, "values")
    val defaultResources = parseResourceDirectory(defaultDir)
    val issues = mutableListOf<String>()

    issues += defaultResources.duplicateErrors.map { "[values] $it" }
    defaultResources.strings.forEach { (name, entry) ->
      if (entry.value.isBlank()) issues += "[values] blank string '$name'"
    }
    defaultResources.plurals.forEach { (name, entry) ->
      if (!entry.items.containsKey("other")) {
        issues += "[values] plural '$name' missing required 'other' quantity"
      }
      entry.items.forEach { (qty, value) ->
        if (value.isBlank()) issues += "[values] blank plural '$name'[$qty]"
      }
    }

    val localeDirs =
      resDir
        .listFiles()
        .orEmpty()
        .filter { it.isDirectory && LOCALE_DIR_REGEX.matches(it.name) }
        .sortedBy { it.name }

    localeDirs.forEach { localeDir ->
      val localized = parseResourceDirectory(localeDir)
      issues += validateLocale(defaultResources, localeDir.name, localized)
    }

    assertTrue("Localization issues found:\n${issues.joinToString("\n")}", issues.isEmpty())
  }

  @Test
  fun localeDirRegex_matchesOnlyLocaleQualifiers() {
    assertTrue(LOCALE_DIR_REGEX.matches("values-en"))
    assertTrue(LOCALE_DIR_REGEX.matches("values-es"))
    assertTrue(LOCALE_DIR_REGEX.matches("values-fr-rCA"))
    assertTrue(LOCALE_DIR_REGEX.matches("values-en-rUS"))
    assertTrue(LOCALE_DIR_REGEX.matches("values-b+es+419"))
    assertTrue(LOCALE_DIR_REGEX.matches("values-b+zh+Hans"))

    assertFalse(LOCALE_DIR_REGEX.matches("values"))
    assertFalse(LOCALE_DIR_REGEX.matches("values-night"))
    assertFalse(LOCALE_DIR_REGEX.matches("values-v31"))
    assertFalse(LOCALE_DIR_REGEX.matches("values-sw600dp"))
    assertFalse(LOCALE_DIR_REGEX.matches("values-land"))
    assertFalse(LOCALE_DIR_REGEX.matches("values-xhdpi"))
  }

  @Test
  fun validator_detectsMissingExtraBlankDuplicateAndPlaceholderMismatches() {
    val defaultRes =
      parseResourceXml(
        """
        <resources xmlns:tools="http://schemas.android.com/tools" tools:locale="fr">
            <string name="app_name" translatable="false">OrthophonApp</string>
            <string name="greeting">Bonjour %1${'$'}s</string>
            <string name="missing_in_en">Manquant</string>
            <string name="blank_in_en">Rempli</string>
            <plurals name="items">
                <item quantity="one">Un élément</item>
                <item quantity="other">%1${'$'}d éléments</item>
            </plurals>
            <plurals name="missing_plural">
                <item quantity="one">%1${'$'}d mot</item>
                <item quantity="other">%1${'$'}d mots</item>
            </plurals>
        </resources>
        """.trimIndent(),
      )
    val brokenEn =
      parseResourceXml(
        """
        <resources>
            <string name="app_name">OtherName</string>
            <string name="greeting">Hello %1${'$'}d</string>
            <string name="blank_in_en">   </string>
            <string name="extra_key">Extra</string>
            <string name="extra_key">Duplicate</string>
            <plurals name="items">
                <item quantity="one">One item</item>
                <item quantity="other">%1${'$'}s items</item>
            </plurals>
        </resources>
        """.trimIndent(),
      )

    val issues = validateLocale(defaultRes, "values-en", brokenEn)

    assertTrue(issues.any { it.contains("duplicate string 'extra_key'") })
    assertTrue(issues.any { it.contains("non-translatable string 'app_name'") })
    assertTrue(issues.any { it.contains("missing string 'missing_in_en'") })
    assertTrue(issues.any { it.contains("blank string 'blank_in_en'") })
    assertTrue(issues.any { it.contains("extra string 'extra_key'") })
    assertTrue(issues.any { it.contains("placeholder mismatch in string 'greeting'") })
    assertTrue(issues.any { it.contains("missing plural 'missing_plural'") })
    assertTrue(issues.any { it.contains("placeholder mismatch in plural 'items'[other]") })
  }

  @Test
  fun validator_acceptsLiteralPercentAndOptionalPluralOnePlaceholder() {
    val defaultRes =
      parseResourceXml(
        """
        <resources xmlns:tools="http://schemas.android.com/tools" tools:locale="fr">
            <string name="app_name" translatable="false">OrthophonApp</string>
            <string name="score">%1${'$'}d. %2${'$'}s (%3${'$'}d %%)</string>
            <plurals name="matches">
                <item quantity="one">Ajoute un indice.</item>
                <item quantity="other">%1${'$'}d personnages correspondent.</item>
            </plurals>
        </resources>
        """.trimIndent(),
      )
    val validEn =
      parseResourceXml(
        """
        <resources>
            <string name="score">%1${'$'}d. %2${'$'}s (%3${'$'}d%%)</string>
            <plurals name="matches">
                <item quantity="one">Add one more clue.</item>
                <item quantity="other">%1${'$'}d characters match.</item>
            </plurals>
        </resources>
        """.trimIndent(),
      )

    assertTrue(validateLocale(defaultRes, "values-en", validEn).isEmpty())
  }

  private fun resolveResDir(): File {
    val direct = File("src/main/res")
    if (direct.isDirectory) return direct
    val fromRoot = File("app/src/main/res")
    check(fromRoot.isDirectory) { "Could not locate app/src/main/res from ${File(".").absolutePath}" }
    return fromRoot
  }

  private fun readToolsLocale(xml: String): String? {
    val doc = newXmlBuilder().parse(InputSource(StringReader(xml)))
    return doc.documentElement.getAttributeNS(TOOLS_NAMESPACE, "locale").ifBlank { null }
  }

  private fun parseResourceDirectory(dir: File): ResourceBundle {
    val strings = linkedMapOf<String, StringEntry>()
    val plurals = linkedMapOf<String, PluralEntry>()
    val duplicates = mutableListOf<String>()

    dir
      .listFiles { file -> file.isFile && file.extension == "xml" }
      .orEmpty()
      .sortedBy { it.name }
      .forEach { file ->
        val parsed = parseResourceXml(file.readText())
        duplicates += parsed.duplicateErrors
        parsed.strings.forEach { (name, entry) ->
          if (strings.put(name, entry) != null) duplicates += "duplicate string '$name'"
        }
        parsed.plurals.forEach { (name, entry) ->
          if (plurals.put(name, entry) != null) duplicates += "duplicate plural '$name'"
        }
      }

    return ResourceBundle(strings, plurals, duplicates)
  }

  private fun parseResourceXml(xml: String): ResourceBundle {
    val doc = newXmlBuilder().parse(InputSource(StringReader(xml)))
    val strings = linkedMapOf<String, StringEntry>()
    val plurals = linkedMapOf<String, PluralEntry>()
    val duplicates = mutableListOf<String>()

    val children = doc.documentElement.childNodes
    for (i in 0 until children.length) {
      val node = children.item(i)
      if (node.nodeType != Node.ELEMENT_NODE) continue
      val element = node as Element
      when (element.tagName) {
        "string" -> parseStringElement(element, strings, duplicates)
        "plurals" -> parsePluralElement(element, plurals, duplicates)
      }
    }

    return ResourceBundle(strings, plurals, duplicates)
  }

  private fun parseStringElement(
    element: Element,
    target: MutableMap<String, StringEntry>,
    duplicates: MutableList<String>,
  ) {
    val name = element.getAttribute("name")
    val translatable = element.getAttribute("translatable") != "false"
    val entry = StringEntry(value = element.textContent, translatable = translatable)
    if (target.put(name, entry) != null) duplicates += "duplicate string '$name'"
  }

  private fun parsePluralElement(
    element: Element,
    target: MutableMap<String, PluralEntry>,
    duplicates: MutableList<String>,
  ) {
    val name = element.getAttribute("name")
    val translatable = element.getAttribute("translatable") != "false"
    val items = linkedMapOf<String, String>()
    val itemNodes = element.getElementsByTagName("item")
    for (j in 0 until itemNodes.length) {
      val item = itemNodes.item(j) as Element
      val qty = item.getAttribute("quantity")
      if (items.put(qty, item.textContent) != null) duplicates += "duplicate plural '$name'[$qty]"
    }
    if (target.put(name, PluralEntry(items, translatable)) != null) duplicates += "duplicate plural '$name'"
  }

  private fun validateLocale(
    defaultRes: ResourceBundle,
    localeName: String,
    localized: ResourceBundle,
  ): List<String> {
    val issues = mutableListOf<String>()
    issues += localized.duplicateErrors.map { "[$localeName] $it" }
    validateStrings(defaultRes.strings, localized.strings, localeName, issues)
    validatePlurals(defaultRes.plurals, localized.plurals, localeName, issues)
    return issues
  }

  private fun validateStrings(
    defaults: Map<String, StringEntry>,
    localized: Map<String, StringEntry>,
    localeName: String,
    issues: MutableList<String>,
  ) {
    defaults.forEach { (name, defaultEntry) ->
      if (!defaultEntry.translatable) return@forEach
      val locEntry = localized[name]
      if (locEntry == null) {
        issues += "[$localeName] missing string '$name'"
      } else if (defaultEntry.value.isNotBlank() && locEntry.value.isBlank()) {
        issues += "[$localeName] blank string '$name'"
      } else {
        val expected = extractPlaceholders(defaultEntry.value)
        val actual = extractPlaceholders(locEntry.value)
        if (expected != actual) {
          issues += "[$localeName] placeholder mismatch in string '$name': expected $expected, got $actual"
        }
      }
    }

    localized.keys.forEach { name ->
      val defaultEntry = defaults[name]
      if (defaultEntry == null) {
        issues += "[$localeName] extra string '$name'"
      } else if (!defaultEntry.translatable) {
        issues += "[$localeName] non-translatable string '$name' must not be overridden"
      }
    }
  }

  private fun validatePlurals(
    defaults: Map<String, PluralEntry>,
    localized: Map<String, PluralEntry>,
    localeName: String,
    issues: MutableList<String>,
  ) {
    defaults.forEach { (name, defaultEntry) ->
      if (!defaultEntry.translatable) return@forEach
      val locEntry = localized[name]
      if (locEntry == null) {
        issues += "[$localeName] missing plural '$name'"
        return@forEach
      }
      val defaultOther = defaultEntry.items["other"].orEmpty()
      val otherPlaceholders = extractPlaceholders(defaultOther)
      val locOther = locEntry.items["other"]
      if (locOther == null) {
        issues += "[$localeName] plural '$name' missing required 'other' quantity"
      } else if (extractPlaceholders(locOther) != otherPlaceholders) {
        val actual = extractPlaceholders(locOther)
        issues +=
          "[$localeName] placeholder mismatch in plural '$name'[other]: expected $otherPlaceholders, got $actual"
      }
      locEntry.items.forEach { (qty, value) ->
        if (defaultOther.isNotBlank() && value.isBlank()) {
          issues += "[$localeName] blank plural '$name'[$qty]"
        }
        val actual = extractPlaceholders(value)
        if (qty != "other" && !otherPlaceholders.containsAll(actual)) {
          issues +=
            "[$localeName] placeholder mismatch in plural '$name'[$qty]: $actual not in $otherPlaceholders"
        }
      }
    }

    localized.keys.forEach { name ->
      val defaultEntry = defaults[name]
      if (defaultEntry == null) {
        issues += "[$localeName] extra plural '$name'"
      } else if (!defaultEntry.translatable) {
        issues += "[$localeName] non-translatable plural '$name' must not be overridden"
      }
    }
  }

  private fun extractPlaceholders(text: String): List<String> =
    PLACEHOLDER_REGEX
      .findAll(text)
      .map { it.value }
      .filter { it != "%%" }
      .sorted()
      .toList()

  private fun newXmlBuilder() =
    DocumentBuilderFactory
      .newInstance()
      .apply {
        isNamespaceAware = true
        setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true)
        setFeature("http://apache.org/xml/features/disallow-doctype-decl", true)
      }.newDocumentBuilder()

  private data class StringEntry(
    val value: String,
    val translatable: Boolean,
  )

  private data class PluralEntry(
    val items: Map<String, String>,
    val translatable: Boolean,
  )

  private data class ResourceBundle(
    val strings: Map<String, StringEntry>,
    val plurals: Map<String, PluralEntry>,
    val duplicateErrors: List<String>,
  )

  private companion object {
    const val TOOLS_NAMESPACE = "http://schemas.android.com/tools"
    val LOCALE_DIR_REGEX = Regex("""^values-(?:b\+[a-zA-Z]{2,3}(?:\+[a-zA-Z0-9]+)*|[a-z]{2}(?:-r[A-Z]{2})?)$""")
    val PLACEHOLDER_REGEX = Regex("""%%|%(?:[1-9]\d*\$)?[-+# 0,(]*\d*(?:\.\d+)?[a-zA-Z]""")
  }
}
