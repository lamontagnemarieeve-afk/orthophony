import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.testing.Test
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.compose.compiler)
  alias(libs.plugins.detekt)
}

android {
  // Stable internal namespace; kept separate from applicationId so rebranding does not require moving Kotlin files.
  namespace = "com.orthophonie.app"
  compileSdk = 37

  defaultConfig {
    applicationId = providers.gradleProperty("APP_APPLICATION_ID").getOrElse("com.orthophonie.orthophonapp")
    minSdk = 24
    targetSdk = 37
    versionCode = 1
    versionName = "1.0.0"

    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
  }

  buildTypes {
    debug {
      enableUnitTestCoverage = true
    }
    release {
      isMinifyEnabled = false
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
    }
  }

  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
  }

  buildFeatures {
    compose = true
    aidl = false
    buildConfig = true
    shaders = false
  }

  androidResources {
    generateLocaleConfig = true
  }

  packaging {
    resources {
      excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }
  }

  // After updateLintBaselineDebug, replace `$HOME/.../gradle/libs.versions.toml` with `../gradle/libs.versions.toml`.
  lint {
    warningsAsErrors = true
    abortOnError = true
    baseline = rootProject.file("config/lint/baseline.xml")
    error +=
      setOf(
        "MissingTranslation",
        "ExtraTranslation",
        "MissingQuantity",
        "ImpliedQuantity",
        "MissingDefaultResource",
        "StringFormatMatches",
        "StringFormatCount",
        "StringFormatInvalid",
        "StringEscaping",
        "Untranslatable",
        "LocaleFolder",
        "ContentDescription",
        "KeyboardInaccessibleWidget",
        "ClickableViewAccessibility",
        "LabelFor",
      )
  }
}

kotlin {
  compilerOptions {
    jvmTarget.set(JvmTarget.JVM_17)
  }
}

detekt {
  buildUponDefaultConfig = true
  allRules = false
  config.setFrom(rootProject.file("config/detekt/detekt.yml"))
  baseline.set(rootProject.file("config/detekt/baseline.xml"))
}

// Re-run LocalizationCompletenessTest when only XML or resources.properties files change.
tasks.withType<Test>().configureEach {
  inputs.dir(layout.projectDirectory.dir("src/main/res")).withPathSensitivity(PathSensitivity.RELATIVE)
}

dependencies {
  val composeBom = platform(libs.androidx.compose.bom)
  implementation(composeBom)
  androidTestImplementation(composeBom)

  implementation(libs.androidx.core.ktx)
  implementation(libs.androidx.lifecycle.runtime.ktx)
  implementation(libs.androidx.activity.compose)

  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.compose.ui.tooling.preview)
  implementation(libs.androidx.compose.material3)

  debugImplementation(libs.androidx.compose.ui.tooling)
  debugImplementation(libs.androidx.compose.ui.test.manifest)

  testImplementation(libs.junit)
  testImplementation(libs.mockk)
  testImplementation(libs.kotest.assertions.core)

  androidTestImplementation(libs.kotest.assertions.core)
  androidTestImplementation(libs.androidx.compose.ui.test.junit4)
  androidTestImplementation(libs.androidx.test.core)
  androidTestImplementation(libs.androidx.test.ext.junit)
  androidTestImplementation(libs.androidx.test.espresso.core)
}
