package com.orthophonie.app

import io.kotest.assertions.withClue
import io.kotest.inspectors.forAtLeastOne
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import org.junit.Test
import org.w3c.dom.Document
import org.w3c.dom.Element
import org.w3c.dom.Node
import org.w3c.dom.NodeList
import org.xml.sax.InputSource
import java.io.File
import java.io.StringReader
import java.util.Properties
import javax.xml.XMLConstants
import javax.xml.parsers.DocumentBuilder
import javax.xml.parsers.DocumentBuilderFactory

/**
 * Verifies default-locale configuration and guards every future `values-<locale>` directory against
 * missing keys, extra keys, blank copy, duplicate names, and format-placeholder mismatches.
 */
class LocalizationCompletenessTest {
  @Test
  fun `Given the resource properties, When the default locale is read, Then it is set`() {
    // Arrange
    val resourcePropertiesFile: File = anExistingResourceFile("resources.properties")

    // Act
    val configuredLocale: String? = readUnqualifiedResLocale(resourcePropertiesFile)

    // Assert
    withClue("resources.properties must set unqualifiedResLocale") {
      configuredLocale.isNullOrEmpty().shouldBeFalse()
    }
  }

  @Test
  fun `Given a configured default locale, When the default strings declare theirs, Then both match`() {
    // Arrange
    val configuredLocale: String? = readUnqualifiedResLocale(anExistingResourceFile("resources.properties"))
    val defaultStringsFile: File = anExistingResourceFile("values/strings.xml")

    // Act
    val toolsLocale: String? = readToolsLocale(defaultStringsFile.readText())

    // Assert
    withClue("resources.properties unqualifiedResLocale must match tools:locale in values/strings.xml") {
      toolsLocale shouldBe configuredLocale
    }
  }

  @Test
  fun `Given the default resources, When their names are read, Then none is defined twice`() {
    // Arrange
    val defaultDirectory: File = File(resolveResourceDirectory(), "values")

    // Act
    val defaultResources: ResourceBundle = parseResourceDirectory(defaultDirectory)

    // Assert
    defaultResources.duplicateErrors.shouldBeEmpty()
  }

  @Test
  fun `Given the default resources, When their copy is read, Then none of it is blank`() {
    // Arrange
    val defaultResources: ResourceBundle = theDefaultResources()

    // Act
    val blankCopy: List<String> = findBlankCopy(defaultResources)

    // Assert
    blankCopy.shouldBeEmpty()
  }

  @Test
  fun `Given the default plurals, When their quantities are read, Then each one has an 'other' form`() {
    // Arrange
    val defaultResources: ResourceBundle = theDefaultResources()

    // Act
    val pluralsWithoutOther: Set<String> = defaultResources.plurals.filterValues { "other" !in it.items }.keys

    // Assert
    pluralsWithoutOther.shouldBeEmpty()
  }

  @Test
  fun `Given every translation, When compared with the default resources, Then it is complete and consistent`() {
    // Arrange
    val defaultResources: ResourceBundle = theDefaultResources()
    val localeDirectories: List<File> = findLocaleDirectories()

    // Act
    val issues: List<String> =
      localeDirectories.flatMap { validateLocale(defaultResources, it.name, parseResourceDirectory(it)) }

    // Assert
    withClue("Localization issues found:\n${issues.joinToString("\n")}") {
      issues.shouldBeEmpty()
    }
  }

  @Test
  fun `Given locale resource directory names, When they are matched, Then all are recognised as locales`() {
    // Arrange
    val localeDirectoryNames: List<String> =
      listOf(
        "values-en",
        "values-es",
        "values-fr-rCA",
        "values-en-rUS",
        "values-b+es+419",
        "values-b+zh+Hans",
      )

    // Act
    val unrecognisedNames: List<String> = localeDirectoryNames.filterNot(LOCALE_DIR_REGEX::matches)

    // Assert
    unrecognisedNames.shouldBeEmpty()
  }

  @Test
  fun `Given non-locale resource directory names, When they are matched, Then none is taken for a locale`() {
    // Arrange
    val otherDirectoryNames: List<String> =
      listOf(
        "values",
        "values-night",
        "values-v31",
        "values-sw600dp",
        "values-land",
        "values-xhdpi",
      )

    // Act
    val namesTakenForLocales: List<String> = otherDirectoryNames.filter(LOCALE_DIR_REGEX::matches)

    // Assert
    namesTakenForLocales.shouldBeEmpty()
  }

  @Test
  fun `Given a key defined twice in a translation, When it is validated, Then the duplicate is reported`() {
    // Arrange
    val defaultResources: ResourceBundle =
      aDefaultResourceBundle(
        """
          <string name="extra_key">Supplément</string>
          """,
      )
    val englishResources: ResourceBundle =
      aTranslatedResourceBundle(
        """
          <string name="extra_key">Extra</string>
          <string name="extra_key">Duplicate</string>
          """,
      )

    // Act
    val issues: List<String> = validateLocale(defaultResources, "values-en", englishResources)

    // Assert
    issues.forAtLeastOne { it shouldContain "duplicate string 'extra_key'" }
  }

  @Test
  fun `Given an overridden non-translatable string, When it is validated, Then the override is reported`() {
    // Arrange
    val defaultResources: ResourceBundle =
      aDefaultResourceBundle(
        """
          <string name="app_name" translatable="false">OrthophonApp</string>
          """,
      )
    val englishResources: ResourceBundle =
      aTranslatedResourceBundle(
        """
          <string name="app_name">OtherName</string>
          """,
      )

    // Act
    val issues: List<String> = validateLocale(defaultResources, "values-en", englishResources)

    // Assert
    issues.forAtLeastOne { it shouldContain "non-translatable string 'app_name'" }
  }

  @Test
  fun `Given an untranslated string, When the translation is validated, Then the missing string is reported`() {
    // Arrange
    val defaultResources: ResourceBundle =
      aDefaultResourceBundle(
        """
          <string name="missing_in_en">Manquant</string>
          """,
      )
    val englishResources: ResourceBundle =
      aTranslatedResourceBundle("")

    // Act
    val issues: List<String> = validateLocale(defaultResources, "values-en", englishResources)

    // Assert
    issues.forAtLeastOne { it shouldContain "missing string 'missing_in_en'" }
  }

  @Test
  fun `Given a blank translated string, When the translation is validated, Then the blank string is reported`() {
    // Arrange
    val defaultResources: ResourceBundle =
      aDefaultResourceBundle(
        """
          <string name="blank_in_en">Rempli</string>
          """,
      )
    val englishResources: ResourceBundle =
      aTranslatedResourceBundle(
        """
          <string name="blank_in_en">   </string>
          """,
      )

    // Act
    val issues: List<String> = validateLocale(defaultResources, "values-en", englishResources)

    // Assert
    issues.forAtLeastOne { it shouldContain "blank string 'blank_in_en'" }
  }

  @Test
  fun `Given a string unknown to the default locale, When it is validated, Then the extra string is reported`() {
    // Arrange
    val defaultResources: ResourceBundle =
      aDefaultResourceBundle("")
    val englishResources: ResourceBundle =
      aTranslatedResourceBundle(
        """
          <string name="extra_key">Extra</string>
          """,
      )

    // Act
    val issues: List<String> = validateLocale(defaultResources, "values-en", englishResources)

    // Assert
    issues.forAtLeastOne { it shouldContain "extra string 'extra_key'" }
  }

  @Test
  fun `Given a changed string placeholder type, When it is validated, Then the mismatch is reported`() {
    // Arrange
    val defaultResources: ResourceBundle =
      aDefaultResourceBundle(
        """
          <string name="greeting">Bonjour %1${'$'}s</string>
          """,
      )
    val englishResources: ResourceBundle =
      aTranslatedResourceBundle(
        """
          <string name="greeting">Hello %1${'$'}d</string>
          """,
      )

    // Act
    val issues: List<String> = validateLocale(defaultResources, "values-en", englishResources)

    // Assert
    issues.forAtLeastOne { it shouldContain "placeholder mismatch in string 'greeting'" }
  }

  @Test
  fun `Given an untranslated plural, When the translation is validated, Then the missing plural is reported`() {
    // Arrange
    val defaultResources: ResourceBundle =
      aDefaultResourceBundle(
        """
          <plurals name="missing_plural">
              <item quantity="one">%1${'$'}d mot</item>
              <item quantity="other">%1${'$'}d mots</item>
          </plurals>
          """,
      )
    val englishResources: ResourceBundle =
      aTranslatedResourceBundle("")

    // Act
    val issues: List<String> = validateLocale(defaultResources, "values-en", englishResources)

    // Assert
    issues.forAtLeastOne { it shouldContain "missing plural 'missing_plural'" }
  }

  @Test
  fun `Given a changed plural placeholder type, When it is validated, Then the mismatch is reported`() {
    // Arrange
    val defaultResources: ResourceBundle =
      aDefaultResourceBundle(
        """
          <plurals name="items">
              <item quantity="one">Un élément</item>
              <item quantity="other">%1${'$'}d éléments</item>
          </plurals>
          """,
      )
    val englishResources: ResourceBundle =
      aTranslatedResourceBundle(
        """
          <plurals name="items">
              <item quantity="one">One item</item>
              <item quantity="other">%1${'$'}s items</item>
          </plurals>
          """,
      )

    // Act
    val issues: List<String> = validateLocale(defaultResources, "values-en", englishResources)

    // Assert
    issues.forAtLeastOne { it shouldContain "placeholder mismatch in plural 'items'[other]" }
  }

  @Test
  fun `Given two defects in a translation, When it is validated, Then both are reported`() {
    // Arrange
    val defaultResources: ResourceBundle =
      aDefaultResourceBundle(
        """
          <string name="missing_in_en">Manquant</string>
          """,
      )
    val englishResources: ResourceBundle =
      aTranslatedResourceBundle(
        """
          <string name="extra_key">Extra</string>
          """,
      )

    // Act
    val issues: List<String> = validateLocale(defaultResources, "values-en", englishResources)

    // Assert
    issues.forAtLeastOne { it shouldContain "missing string 'missing_in_en'" }
    issues.forAtLeastOne { it shouldContain "extra string 'extra_key'" }
  }

  @Test
  fun `Given a literal percent spaced differently, When the translation is validated, Then it is accepted`() {
    // Arrange
    val defaultResources: ResourceBundle =
      aDefaultResourceBundle(
        """
          <string name="score">%1${'$'}d. %2${'$'}s (%3${'$'}d %%)</string>
          """,
      )
    val englishResources: ResourceBundle =
      aTranslatedResourceBundle(
        """
          <string name="score">%1${'$'}d. %2${'$'}s (%3${'$'}d%%)</string>
          """,
      )

    // Act
    val issues: List<String> = validateLocale(defaultResources, "values-en", englishResources)

    // Assert
    issues.shouldBeEmpty()
  }

  @Test
  fun `Given a plural 'one' form without a placeholder, When it is validated, Then it is accepted`() {
    // Arrange
    val defaultResources: ResourceBundle =
      aDefaultResourceBundle(
        """
          <plurals name="matches">
              <item quantity="one">Ajoute un indice.</item>
              <item quantity="other">%1${'$'}d personnages correspondent.</item>
          </plurals>
          """,
      )
    val englishResources: ResourceBundle =
      aTranslatedResourceBundle(
        """
          <plurals name="matches">
              <item quantity="one">Add one more clue.</item>
              <item quantity="other">%1${'$'}d characters match.</item>
          </plurals>
          """,
      )

    // Act
    val issues: List<String> = validateLocale(defaultResources, "values-en", englishResources)

    // Assert
    issues.shouldBeEmpty()
  }

  @Test
  fun `Given an untranslated non-translatable string, When the translation is validated, Then it is accepted`() {
    // Arrange
    val defaultResources: ResourceBundle =
      aDefaultResourceBundle(
        """
          <string name="app_name" translatable="false">OrthophonApp</string>
          """,
      )
    val englishResources: ResourceBundle =
      aTranslatedResourceBundle("")

    // Act
    val issues: List<String> = validateLocale(defaultResources, "values-en", englishResources)

    // Assert
    issues.shouldBeEmpty()
  }

  private fun resolveResourceDirectory(): File {
    val direct: File = File("src/main/res")
    if (direct.isDirectory) return direct
    val fromRoot: File = File("app/src/main/res")
    check(fromRoot.isDirectory) { "Could not locate app/src/main/res from ${File(".").absolutePath}" }
    return fromRoot
  }

  private fun anExistingResourceFile(relativePath: String): File {
    val resourceFile: File = File(resolveResourceDirectory(), relativePath)
    withClue("Missing ${resourceFile.path}") { resourceFile.isFile.shouldBeTrue() }
    return resourceFile
  }

  private fun readUnqualifiedResLocale(resourcePropertiesFile: File): String? {
    val resourceProperties: Properties = Properties().apply { resourcePropertiesFile.inputStream().use(::load) }
    return resourceProperties.getProperty("unqualifiedResLocale")?.trim()
  }

  private fun theDefaultResources(): ResourceBundle = parseResourceDirectory(File(resolveResourceDirectory(), "values"))

  private fun findLocaleDirectories(): List<File> =
    resolveResourceDirectory()
      .listFiles()
      .orEmpty()
      .filter { it.isDirectory && LOCALE_DIR_REGEX.matches(it.name) }
      .sortedBy { it.name }

  private fun findBlankCopy(resources: ResourceBundle): List<String> {
    val blankStrings: List<String> =
      resources.strings
        .filterValues { it.value.isBlank() }
        .keys
        .toList()
    val blankPluralForms: List<String> =
      resources.plurals.flatMap { (name, entry) ->
        entry.items
          .filterValues { it.isBlank() }
          .keys
          .map { quantity -> "$name[$quantity]" }
      }
    return blankStrings + blankPluralForms
  }

  private fun aDefaultResourceBundle(entries: String): ResourceBundle =
    parseResourceXml(
      """<resources xmlns:tools="$TOOLS_NAMESPACE" tools:locale="fr">${entries.trimIndent()}</resources>""",
    )

  private fun aTranslatedResourceBundle(entries: String): ResourceBundle =
    parseResourceXml("<resources>${entries.trimIndent()}</resources>")

  private fun readToolsLocale(xml: String): String? {
    val document: Document = newXmlBuilder().parse(InputSource(StringReader(xml)))
    return document.documentElement.getAttributeNS(TOOLS_NAMESPACE, "locale").ifBlank { null }
  }

  private fun parseResourceDirectory(resourceDirectory: File): ResourceBundle {
    val strings: LinkedHashMap<String, StringEntry> = linkedMapOf<String, StringEntry>()
    val plurals: LinkedHashMap<String, PluralEntry> = linkedMapOf<String, PluralEntry>()
    val duplicates: MutableList<String> = mutableListOf<String>()

    resourceDirectory
      .listFiles { file -> file.isFile && file.extension == "xml" }
      .orEmpty()
      .sortedBy { it.name }
      .forEach { file ->
        val parsedFile: ResourceBundle = parseResourceXml(file.readText())
        duplicates += parsedFile.duplicateErrors
        parsedFile.strings.forEach { (name, entry) ->
          if (strings.put(name, entry) != null) duplicates += "duplicate string '$name'"
        }
        parsedFile.plurals.forEach { (name, entry) ->
          if (plurals.put(name, entry) != null) duplicates += "duplicate plural '$name'"
        }
      }

    return ResourceBundle(strings, plurals, duplicates)
  }

  private fun parseResourceXml(xml: String): ResourceBundle {
    val document: Document = newXmlBuilder().parse(InputSource(StringReader(xml)))
    val strings: LinkedHashMap<String, StringEntry> = linkedMapOf<String, StringEntry>()
    val plurals: LinkedHashMap<String, PluralEntry> = linkedMapOf<String, PluralEntry>()
    val duplicates: MutableList<String> = mutableListOf<String>()

    val resourceNodes: NodeList = document.documentElement.childNodes
    for (i in 0 until resourceNodes.length) {
      val node: Node = resourceNodes.item(i)
      if (node.nodeType != Node.ELEMENT_NODE) continue
      val element: Element = node as Element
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
    val name: String = element.getAttribute("name")
    val translatable: Boolean = element.getAttribute("translatable") != "false"
    val entry: StringEntry = StringEntry(value = element.textContent, translatable = translatable)
    if (target.put(name, entry) != null) duplicates += "duplicate string '$name'"
  }

  private fun parsePluralElement(
    element: Element,
    target: MutableMap<String, PluralEntry>,
    duplicates: MutableList<String>,
  ) {
    val name: String = element.getAttribute("name")
    val translatable: Boolean = element.getAttribute("translatable") != "false"
    val items: LinkedHashMap<String, String> = linkedMapOf<String, String>()
    val itemNodes: NodeList = element.getElementsByTagName("item")
    for (j in 0 until itemNodes.length) {
      val item: Element = itemNodes.item(j) as Element
      val quantity: String = item.getAttribute("quantity")
      if (items.put(quantity, item.textContent) != null) duplicates += "duplicate plural '$name'[$quantity]"
    }
    if (target.put(name, PluralEntry(items, translatable)) != null) duplicates += "duplicate plural '$name'"
  }

  private fun validateLocale(
    defaultResources: ResourceBundle,
    localeName: String,
    localized: ResourceBundle,
  ): List<String> {
    val issues: MutableList<String> = mutableListOf<String>()
    issues += localized.duplicateErrors.map { "[$localeName] $it" }
    validateStrings(defaultResources.strings, localized.strings, localeName, issues)
    validatePlurals(defaultResources.plurals, localized.plurals, localeName, issues)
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
      val localizedEntry: StringEntry? = localized[name]
      if (localizedEntry == null) {
        issues += "[$localeName] missing string '$name'"
      } else if (defaultEntry.value.isNotBlank() && localizedEntry.value.isBlank()) {
        issues += "[$localeName] blank string '$name'"
      } else {
        val expected: List<String> = extractPlaceholders(defaultEntry.value)
        val actual: List<String> = extractPlaceholders(localizedEntry.value)
        if (expected != actual) {
          issues += "[$localeName] placeholder mismatch in string '$name': expected $expected, got $actual"
        }
      }
    }

    localized.keys.forEach { name ->
      val defaultEntry: StringEntry? = defaults[name]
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
      val localizedEntry: PluralEntry? = localized[name]
      if (localizedEntry == null) {
        issues += "[$localeName] missing plural '$name'"
        return@forEach
      }
      val defaultOther: String = defaultEntry.items["other"].orEmpty()
      val otherPlaceholders: List<String> = extractPlaceholders(defaultOther)
      val localizedOther: String? = localizedEntry.items["other"]
      if (localizedOther == null) {
        issues += "[$localeName] plural '$name' missing required 'other' quantity"
      } else if (extractPlaceholders(localizedOther) != otherPlaceholders) {
        val actual: List<String> = extractPlaceholders(localizedOther)
        issues +=
          "[$localeName] placeholder mismatch in plural '$name'[other]: expected $otherPlaceholders, got $actual"
      }
      localizedEntry.items.forEach { (quantity, value) ->
        if (defaultOther.isNotBlank() && value.isBlank()) {
          issues += "[$localeName] blank plural '$name'[$quantity]"
        }
        val actual: List<String> = extractPlaceholders(value)
        if (quantity != "other" && !otherPlaceholders.containsAll(actual)) {
          issues +=
            "[$localeName] placeholder mismatch in plural '$name'[$quantity]: $actual not in $otherPlaceholders"
        }
      }
    }

    localized.keys.forEach { name ->
      val defaultEntry: PluralEntry? = defaults[name]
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

  private fun newXmlBuilder(): DocumentBuilder =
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
    const val TOOLS_NAMESPACE: String = "http://schemas.android.com/tools"
    val LOCALE_DIR_REGEX: Regex = Regex("""^values-(?:b\+[a-zA-Z]{2,3}(?:\+[a-zA-Z0-9]+)*|[a-z]{2}(?:-r[A-Z]{2})?)$""")
    val PLACEHOLDER_REGEX: Regex = Regex("""%%|%(?:[1-9]\d*\$)?[-+# 0,(]*\d*(?:\.\d+)?[a-zA-Z]""")
  }
}
