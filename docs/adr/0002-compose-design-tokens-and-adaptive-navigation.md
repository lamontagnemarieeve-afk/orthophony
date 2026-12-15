# 0002. Compose Design Tokens and Adaptive Navigation Shell

Date: 2026-12-13

## Status

Accepted

## Context

OrthophonApp requires consistent padding, typography, shape hierarchy, accessible touch targets (`>= 48.dp`), and seamless adaptation across phones (`< 600dp`), medium tablets/foldables (`600dp..839dp`), and expanded tablets (`>= 840dp`) without introducing unapproved external libraries.

In older Android XML View projects, spacing and styles lived in `res/values/dimens.xml` and `styles.xml`. In modern Jetpack Compose + Material 3, XML dimension resources bypass Kotlin type safety and cannot dynamically adapt to Compose window-size breakpoints.

## Decision

> We will use typed Kotlin design tokens via `CompositionLocalProvider` in `AppTheme`, paired with a zero-dependency Material 3 adaptive navigation shell (`AppNavigationShell`) and shared screen container/surface primitives.

Key structural rules:
1. **Typed Compose Tokens over XML `dimens.xml`:** Keep `res/values/themes.xml` minimal for the window launch theme only. Define colors (`BrandColors.kt`), spacing/layout tokens (`Spacing.kt` on a 4dp grid), shapes (`Shape.kt`), and typography (`Type.kt`) in Kotlin and expose them via `AppTheme.spacing`, `AppTheme.layoutType`, and `MaterialTheme`.
2. **Coherent Layout & Component Primitives:** Screens render inside `ScreenContentContainer` (enforcing `Scaffold` inset consumption, adaptive margins, and `maxContentWidth`) and use shared surface components (`AppElevatedCard`, `AppOutlinedCard`, `AppPrimaryButton`, `AppSectionHeader`) that guarantee `>= 48.dp` touch targets and TalkBack semantics.
3. **Adaptive Navigation Chrome:** `AppNavigationShell` switches between `NavigationBar` (`COMPACT`), `NavigationRail` (`MEDIUM` or short landscape viewports), and `PermanentNavigationDrawer` (`EXPANDED`), backed by a saveable `AppNavigator` state holder and `BackHandler`.
4. **Vector Drawables for Chrome Icons:** Use lightweight 24dp Android vector drawables in `res/drawable/` instead of adding `material-icons-extended`.

## Consequences

- **Positive:**
  - Enforces uniform spacing, shapes, contrast, and `>= 48.dp` touch targets across all screens and breakpoints.
  - Zero new Gradle dependencies; navigation state and spacing calculations are pure Kotlin/Compose and unit-tested.
  - Changing the brand palette or spacing scale happens in one place (`ui/theme/`).
- **Negative / Trade-offs:**
  - If deep-linked multi-argument exercise flows grow complex later, `AppNavigator` may be superseded or backed by `androidx.navigation:navigation-compose` (subject to Dependency Governance approval).
- **Neutral:**
  - All user-facing navigation and screen copy remains centralized in `res/values/strings.xml` with French (`fr`) as the primary target language.
