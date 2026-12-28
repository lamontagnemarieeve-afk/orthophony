package com.orthophonie.app.ui.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.orthophonie.app.R

/**
 * Top-level navigation destinations rendered by [AppNavigationShell].
 */
enum class AppDestination(
  @param:StringRes val labelRes: Int,
  @param:StringRes val titleRes: Int,
  @param:StringRes val contentDescriptionRes: Int,
  @param:DrawableRes val iconRes: Int,
) {
  HOME(
    labelRes = R.string.nav_home,
    titleRes = R.string.home_title,
    contentDescriptionRes = R.string.nav_home_cd,
    iconRes = R.drawable.ic_nav_home,
  ),
  EXERCISES(
    labelRes = R.string.nav_exercises,
    titleRes = R.string.exercises_title,
    contentDescriptionRes = R.string.nav_exercises_cd,
    iconRes = R.drawable.ic_nav_exercises,
  ),
  PROFILE(
    labelRes = R.string.nav_profile,
    titleRes = R.string.profile_title,
    contentDescriptionRes = R.string.nav_profile_cd,
    iconRes = R.drawable.ic_nav_profile,
  ),
  SETTINGS(
    labelRes = R.string.nav_settings,
    titleRes = R.string.settings_title,
    contentDescriptionRes = R.string.nav_settings_cd,
    iconRes = R.drawable.ic_nav_settings,
  ),
}
