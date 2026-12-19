package cz.banger.fit.home

enum class ShellDestination(
    val label: Int,
    val heading: Int,
    val description: Int,
) {
    HOME(R.string.nav_home, R.string.home_heading, R.string.home_description),
    PLAN(R.string.nav_plan, R.string.nav_plan, R.string.plan_description),
    COACH(R.string.nav_coach, R.string.nav_coach, R.string.coach_description),
    ACTIVITIES(R.string.nav_activities, R.string.nav_activities, R.string.activities_description),
    INSIGHTS(R.string.nav_insights, R.string.nav_insights, R.string.insights_description),
    SETTINGS(R.string.nav_settings, R.string.nav_settings, R.string.settings_description),
}

enum class ShellAppearance(val label: Int) {
    SYSTEM(R.string.appearance_system),
    LIGHT(R.string.appearance_light),
    DARK(R.string.appearance_dark),
}
