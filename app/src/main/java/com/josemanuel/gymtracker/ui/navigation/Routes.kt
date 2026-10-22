package com.josemanuel.gymtracker.ui.navigation

object Routes {

    const val HOME = "home"

    const val WORKOUT_START = "workout_start"
    const val ROUTINE_SELECTION = "routine_selection"
    const val WORKOUT = "workout"
    const val WORKOUT_SUMMARY = "workout_summary/{workoutId}"
    const val WORKOUT_DETAIL = "workout_detail/{workoutId}"

    const val ROUTINES = "routines"
    const val ROUTINE_CREATE = "routine/create"
    const val ROUTINE_DETAIL = "routine/{routineId}"
    const val ROUTINE_EDIT = "routine/{routineId}/edit"
    const val ROUTINE_EXERCISE_SELECTION =
        "routine/{routineId}/add_exercise"

    const val EXERCISE_SELECTION = "exercise_selection"
    const val EXERCISE_CREATE = "exercise/create"
    const val EXERCISE_EDIT = "exercise/{exerciseId}/edit"

    const val EXERCISES = "exercises"

    const val HISTORY = "history"

    const val PROGRESS = "progress"
    const val EXERCISE_PROGRESS = "progress/exercise/{exerciseId}"
}