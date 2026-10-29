
package com.josemanuel.gymtracker.data.repository

import com.josemanuel.gymtracker.data.local.GymTrackerDatabase
import com.josemanuel.gymtracker.data.local.dao.WorkoutDao
import com.josemanuel.gymtracker.data.local.dao.WorkoutSetDao
import com.josemanuel.gymtracker.data.local.entity.WorkoutEntity
import com.josemanuel.gymtracker.data.local.entity.WorkoutSetEntity
import androidx.room3.withWriteTransaction
import kotlinx.coroutines.flow.Flow
import com.josemanuel.gymtracker.data.repository.ExerciseRepository
import com.josemanuel.gymtracker.domain.model.Workout
import com.josemanuel.gymtracker.domain.model.WorkoutExercise
import com.josemanuel.gymtracker.domain.model.WorkoutSet
import kotlinx.coroutines.flow.first
import com.josemanuel.gymtracker.data.local.dao.WorkoutExerciseDao
import com.josemanuel.gymtracker.data.local.entity.WorkoutExerciseEntity

class WorkoutRepository(
    private val database: GymTrackerDatabase,
    private val workoutDao: WorkoutDao,
    private val workoutSetDao: WorkoutSetDao,
    private val workoutExerciseDao: WorkoutExerciseDao
) {

    fun getAllWorkouts(): Flow<List<WorkoutEntity>> {
        return workoutDao.getAllWorkouts()
    }

    suspend fun getWorkoutById(workoutId: Int): WorkoutEntity? {
        return workoutDao.getWorkoutById(workoutId)
    }

    fun getWorkoutsForRoutine(
        routineId: Int
    ): Flow<List<WorkoutEntity>> {
        return workoutDao.getWorkoutsForRoutine(routineId)
    }

    fun getSetsForWorkout(
        workoutId: Int
    ): Flow<List<WorkoutSetEntity>> {
        return workoutSetDao.getSetsForWorkout(workoutId)
    }

    suspend fun saveWorkout(
        workout: WorkoutEntity,
        sets: List<WorkoutSetEntity>
    ): Int {
        return database.withWriteTransaction {
            val workoutId = workoutDao
                .insertWorkout(workout)
                .toInt()

            val setsWithWorkoutId = sets.map { set ->
                set.copy(
                    id = 0,
                    workoutId = workoutId
                )
            }

            if (setsWithWorkoutId.isNotEmpty()) {
                workoutSetDao.insertWorkoutSets(setsWithWorkoutId)
            }

            workoutId
        }
    }


    suspend fun saveWorkoutExercises(
        workoutId: Int,
        exercises: List<WorkoutExerciseEntity>
    ) {
        database.withWriteTransaction {
            workoutExerciseDao.deleteExercisesForWorkout(workoutId)

            val exercisesWithWorkoutId = exercises.map { exercise ->
                exercise.copy(
                    id = 0,
                    workoutId = workoutId
                )
            }

            if (exercisesWithWorkoutId.isNotEmpty()) {
                workoutExerciseDao.insertWorkoutExercises(
                    exercisesWithWorkoutId
                )
            }
        }
    }


    suspend fun syncWorkoutSets(
        workoutId: Int,
        sets: List<WorkoutSetEntity>
    ) {
        database.withWriteTransaction {
            workoutSetDao.deleteSetsForWorkout(workoutId)

            val setsWithWorkoutId = sets.map { set ->
                set.copy(
                    id = 0,
                    workoutId = workoutId
                )
            }

            if (setsWithWorkoutId.isNotEmpty()) {
                workoutSetDao.insertWorkoutSets(setsWithWorkoutId)
            }
        }
    }

    suspend fun syncWorkout(
        workoutId: Int,
        exercises: List<WorkoutExerciseEntity>,
        sets: List<WorkoutSetEntity>
    ) {
        database.withWriteTransaction {
            // Sustituir los ejercicios guardados.
            workoutExerciseDao.deleteExercisesForWorkout(workoutId)

            val exercisesWithWorkoutId = exercises.map {
                it.copy(
                    id = 0,
                    workoutId = workoutId
                )
            }

            if (exercisesWithWorkoutId.isNotEmpty()) {
                workoutExerciseDao.insertWorkoutExercises(
                    exercisesWithWorkoutId
                )
            }

            // Sustituir las series guardadas.
            workoutSetDao.deleteSetsForWorkout(workoutId)

            val setsWithWorkoutId = sets.map {
                it.copy(
                    id = 0,
                    workoutId = workoutId
                )
            }

            if (setsWithWorkoutId.isNotEmpty()) {
                workoutSetDao.insertWorkoutSets(setsWithWorkoutId)
            }
        }
    }


    suspend fun finishWorkout(
        workoutId: Int,
        sets: List<WorkoutSetEntity>,
        completedAt: Long
    ): Boolean {
        return database.withWriteTransaction {
            val workout = workoutDao.getWorkoutById(workoutId)
                ?: return@withWriteTransaction false

            // Guardar las series definitivas.
            workoutSetDao.deleteSetsForWorkout(workoutId)

            val setsWithWorkoutId = sets.map {
                it.copy(
                    id = 0,
                    workoutId = workoutId
                )
            }

            if (setsWithWorkoutId.isNotEmpty()) {
                workoutSetDao.insertWorkoutSets(setsWithWorkoutId)
            }

            // Marcar el entrenamiento como completado.
            workoutDao.updateWorkout(
                workout.copy(
                    endTime = completedAt,
                    isCompleted = true
                )
            )

            true
        }
    }

    suspend fun getWorkoutWithExercises(
        workoutId: Int,
        exerciseRepository: ExerciseRepository
    ): Workout? {
        val workoutEntity = workoutDao.getWorkoutById(workoutId)
            ?: return null

        val savedExercises = workoutExerciseDao.getExercisesForWorkout(workoutId)
        val savedSets = workoutSetDao.getSetsForWorkout(workoutId).first()

        val exercises = savedExercises.mapNotNull { savedExercise ->
            val exercise = exerciseRepository.getExerciseById(
                savedExercise.exerciseId
            ) ?: return@mapNotNull null

            val exerciseSets = savedSets
                .filter { it.exerciseId == savedExercise.exerciseId }
                .sortedBy { it.setNumber }
                .map { set ->
                    WorkoutSet(
                        setNumber = set.setNumber,
                        weight = set.weight.toDouble(),
                        repetitions = set.repetitions
                    )
                }

            WorkoutExercise(
                id = savedExercise.position + 1,
                name = exercise.name,
                exerciseId = exercise.id,
                sets = exerciseSets
            )
        }

        return Workout(
            id = workoutEntity.id,
            completedAt = workoutEntity.endTime,
            durationSeconds = if (workoutEntity.endTime > 0L) {
                ((workoutEntity.endTime - workoutEntity.startTime) / 1000L)
                    .coerceAtLeast(0L)
            } else {
                0L
            },
            exercises = exercises
        )
    }


    suspend fun updateWorkout(workout: WorkoutEntity) {
        workoutDao.updateWorkout(workout)
    }

    suspend fun deleteWorkout(workout: WorkoutEntity) {
        database.withWriteTransaction {
            workoutSetDao.deleteSetsForWorkout(workout.id)
            workoutExerciseDao.deleteExercisesForWorkout(workout.id)
            workoutDao.deleteWorkout(workout)
        }
    }
}

