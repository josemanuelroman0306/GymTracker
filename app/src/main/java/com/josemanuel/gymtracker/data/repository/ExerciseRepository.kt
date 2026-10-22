
package com.josemanuel.gymtracker.data.repository

import com.josemanuel.gymtracker.data.local.dao.ExerciseDao
import com.josemanuel.gymtracker.data.local.entity.ExerciseEntity
import com.josemanuel.gymtracker.domain.model.Exercise
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ExerciseRepository(
    private val exerciseDao: ExerciseDao
) {

    fun getActiveExercises(): Flow<List<Exercise>> {
        return exerciseDao.getActiveExercises().map { entities ->
            entities.map { entity ->
                Exercise(
                    id = entity.id,
                    name = entity.name,
                    muscleGroup = entity.muscleGroup
                )
            }
        }
    }

    suspend fun addExercise(exercise: Exercise): Long {
        val entity = ExerciseEntity(
            name = exercise.name,
            muscleGroup = exercise.muscleGroup,
            isCustom = true,
            isActive = true
        )

        return exerciseDao.insertExercise(entity)
    }

    suspend fun updateExercise(exercise: Exercise) {
        val existing = exerciseDao.getExerciseById(exercise.id)
            ?: return

        exerciseDao.updateExercise(
            existing.copy(
                name = exercise.name,
                muscleGroup = exercise.muscleGroup
            )
        )
    }

    suspend fun deactivateExercise(exerciseId: Int) {
        exerciseDao.deactivateExercise(exerciseId)
    }

    suspend fun getExerciseById(exerciseId: Int): Exercise? {
        val entity = exerciseDao.getExerciseById(exerciseId)
            ?: return null

        return Exercise(
            id = entity.id,
            name = entity.name,
            muscleGroup = entity.muscleGroup
        )
    }

    suspend fun seedInitialExercisesIfNeeded() {
        if (exerciseDao.getExerciseCount() > 0) return

        val initialExercises = listOf(
            ExerciseEntity(
                name = "Press banca",
                muscleGroup = "Pecho",
                isCustom = false
            ),
            ExerciseEntity(
                name = "Press inclinado con mancuernas",
                muscleGroup = "Pecho",
                isCustom = false
            ),
            ExerciseEntity(
                name = "Dominadas",
                muscleGroup = "Espalda",
                isCustom = false
            ),
            ExerciseEntity(
                name = "Remo con barra",
                muscleGroup = "Espalda",
                isCustom = false
            ),
            ExerciseEntity(
                name = "Sentadilla",
                muscleGroup = "Piernas",
                isCustom = false
            ),
            ExerciseEntity(
                name = "Peso muerto",
                muscleGroup = "Espalda y piernas",
                isCustom = false
            ),
            ExerciseEntity(
                name = "Press militar",
                muscleGroup = "Hombros",
                isCustom = false
            ),
            ExerciseEntity(
                name = "Curl de bíceps",
                muscleGroup = "Bíceps",
                isCustom = false
            ),
            ExerciseEntity(
                name = "Extensiones de tríceps",
                muscleGroup = "Tríceps",
                isCustom = false
            )
        )

        initialExercises.forEach { exercise ->
            exerciseDao.insertExercise(exercise)
        }
    }

}

