package cz.banger.fit.home

import cz.banger.fit.domain.ActivityKind

internal enum class ActivityCategory(
    val kind: ActivityKind,
    val label: Int,
    val description: Int,
    val icon: Int,
) {
    WALK(ActivityKind.WALK, R.string.activity_walk, R.string.activity_walk_description, R.drawable.banger_walk),
    RUN(ActivityKind.RUN, R.string.activity_run, R.string.activity_run_description, R.drawable.banger_run),
    EXERCISE(
        ActivityKind.EXERCISE,
        R.string.activity_exercise,
        R.string.activity_exercise_description,
        R.drawable.banger_exercise,
    ),
    OTHER(ActivityKind.OTHER, R.string.activity_other, R.string.activity_other_description, R.drawable.banger_other),
}

internal val ActivityCategory.artwork: Int
    get() = when (this) {
        ActivityCategory.WALK -> R.drawable.activity_boots
        ActivityCategory.RUN -> R.drawable.activity_sneaker
        ActivityCategory.EXERCISE -> R.drawable.activity_dumbbell
        ActivityCategory.OTHER -> R.drawable.activity_compass
    }
