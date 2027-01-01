# OrthophonApp

Android speech-therapy (*orthophonie*) app built with Kotlin, Jetpack Compose, and Material 3.

It serves the person in care, their caregivers and their *orthophoniste*: see [personas](docs/ontology/personas.md). Domain terms and clinical sources live in [`docs/ontology/`](docs/ontology/README.md).

## Features in This Setup
- **Adaptive Material 3 Navigation Shell** (`AppNavigationShell`):
  - **Phones (`< 600dp`)**: Bottom `NavigationBar` + centered top app bar.
  - **Medium tablets / foldables (`600dp..839dp`) & short landscape viewports**: `NavigationRail` + top app bar.
  - **Expanded tablets (`>= 840dp`)**: `PermanentNavigationDrawer` + top app bar.
- **Typed Compose Design System** (`ui/theme/`):
  - Purple Material 3 light/dark palette (`BrandColors.kt`).
  - Adaptive 4dp-grid spacing & layout tokens (`Spacing.kt`, accessed via `AppTheme.spacing`).
  - Rounded shape hierarchy (`Shape.kt`), scalable typography (`Type.kt`), and shared accessible components (`ScreenContentContainer`, `AppSurfaceComponents.kt`).
- **French-first localization** in `app/src/main/res/values/strings.xml` (`unqualifiedResLocale=fr` in `app/src/main/res/resources.properties`, auto-generated per-app locale config via `generateLocaleConfig = true`, and automated completeness checks via `LocalizationCompletenessTest` + Android Lint).
- Placeholder adaptive launcher icon (`@mipmap/ic_launcher`).

## Adding a Language
1. Add `app/src/main/res/values-<lang>/strings.xml` (e.g., `values-en/strings.xml` or `values-es-rMX/strings.xml`) translating all keys except those marked `translatable="false"`.
2. Run `.\gradlew.bat testDebugUnitTest lintDebug` to verify completeness, format placeholders, plurals, and accessibility lint rules. AGP automatically includes the new locale in the generated `localeConfig`.

## Rebranding Guide
The project keeps internal code symbols generic (`com.orthophonie.app`, `AppTheme`, `Theme.App`) so rebranding only requires updating configuration and resources:

1. **App Display Name & Copy**: Update `app_name` (and localized copy) in `app/src/main/res/values/strings.xml`.
2. **Application ID (Play Store ID)**: Update `APP_APPLICATION_ID` in `gradle.properties` (and optionally `rootProject.name` in `settings.gradle.kts`).
3. **Brand Colors**: Update the palette in `app/src/main/kotlin/com/orthophonie/app/ui/theme/BrandColors.kt`.
4. **App Icon**: Replace the placeholder adaptive icon via Android Studio (**New > Image Asset**) or swap `ic_launcher_foreground.xml` / `ic_launcher_background.xml` and `res/mipmap-*` assets.
