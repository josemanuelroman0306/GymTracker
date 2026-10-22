package com.josemanuel.gymtracker.domain.model

data class Routine(
    val id: Int = 0,
    val name: String,
    val description: String = "",
    val exercises: List<WorkoutExercise> = emptyList()
)
