package com.josemanuel.gymtracker.data.local.dao

data class RoutineWithExerciseRow(
    val routineId: Int,
    val routineName: String,
    val exerciseId: Int?,
    val exerciseName: String?,
    val muscleGroup: String?,
    val position: Int?
)