
package com.josemanuel.gymtracker.domain.model

data class WorkoutExercise(
    val id: Int = 0,
    val name: String,
    val sets: List<WorkoutSet>,
    val exerciseId: Int? = null
)
