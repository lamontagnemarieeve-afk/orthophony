# OrthophonApp

Initial Android mobile & tablet project setup built with Jetpack Compose and Material 3.

## Features in This Setup
- Launches to a clean **Hello, World!** screen.
- Adaptive layout supporting both **phones** (`< 600dp` compact single-column layout) and **tablets / foldables** (`>= 600dp` two-pane wide layout, with no orientation lock).
- Placeholder adaptive launcher icon (`@mipmap/ic_launcher`).

## Rebranding Guide
The project keeps internal code symbols generic (`com.orthophonie.app`, `AppTheme`, `Theme.App`) so rebranding only requires updating configuration and resources:

1. **App Display Name & Copy**: Update `app_name` (and any welcome copy) in `app/src/main/res/values/strings.xml`.
2. **Application ID (Play Store ID)**: Update `APP_APPLICATION_ID` in `gradle.properties` (and optionally `rootProject.name` in `settings.gradle.kts`).
3. **Brand Colors**: Update the palette in `app/src/main/kotlin/com/orthophonie/app/ui/theme/BrandColors.kt`.
4. **App Icon**: Replace the placeholder adaptive icon via Android Studio (**New > Image Asset**) or swap `ic_launcher_foreground.xml` / `ic_launcher_background.xml` and `res/mipmap-*` assets.
