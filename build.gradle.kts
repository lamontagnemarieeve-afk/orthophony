import com.diffplug.spotless.LineEnding

// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
  alias(libs.plugins.android.application) apply false
  alias(libs.plugins.compose.compiler) apply false
  alias(libs.plugins.detekt) apply false
  alias(libs.plugins.spotless)
}

spotless {
  lineEndings = LineEnding.UNIX

  kotlin {
    target("app/src/**/*.kt")
    targetExclude("**/build/**")
    ktlint().setEditorConfigPath(rootProject.file(".editorconfig"))
  }

  kotlinGradle {
    target("*.gradle.kts", "app/*.gradle.kts")
    ktlint().setEditorConfigPath(rootProject.file(".editorconfig"))
  }

  format("xml") {
    target("app/src/**/*.xml")
    targetExclude("**/build/**")
    leadingTabsToSpaces(4)
    trimTrailingWhitespace()
    endWithNewline()
  }

  format("misc") {
    target("*.md", ".editorconfig", ".gitattributes", ".gitignore", "docs/**/*.md")
    leadingTabsToSpaces(2)
    endWithNewline()
  }
}
