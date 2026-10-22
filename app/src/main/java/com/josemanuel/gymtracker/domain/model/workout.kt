package com.josemanuel.gymtracker.domain.model

data class Workout(
    val id: Int = 0,
    val completedAt: Long,
    val durationSeconds: Long,
    val exercises: List<WorkoutExercise>
)