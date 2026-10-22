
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

class WorkoutRepository(
    private val database: GymTrackerDatabase,
    private val workoutDao: WorkoutDao,
    private val workoutSetDao: WorkoutSetDao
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

    suspend fun getWorkoutWithExercises(
        workoutId: Int,
        exerciseRepository: ExerciseRepository
    ): Workout? {
        val workoutEntity = workoutDao.getWorkoutById(workoutId)
            ?: return null

        val sets = workoutSetDao
            .getSetsForWorkout(workoutId)
            .first()

        val exercises = sets
            .groupBy { it.exerciseId }
            .mapNotNull { (exerciseId, exerciseSets) ->
                val exercise = exerciseRepository.getExerciseById(exerciseId)
                    ?: return@mapNotNull null

                WorkoutExercise(
                    id = exerciseId,
                    name = exercise.name,
                    exerciseId = exerciseId,
                    sets = exerciseSets.map { set ->
                        WorkoutSet(
                            setNumber = set.setNumber,
                            weight = set.weight.toDouble(),
                            repetitions = set.repetitions
                        )
                    }
                )
            }

        return Workout(
            id = workoutEntity.id,
            completedAt = workoutEntity.endTime,
            durationSeconds = (
                    (workoutEntity.endTime - workoutEntity.startTime) / 1000
                    ).coerceAtLeast(0),
            exercises = exercises
        )
    }

    suspend fun updateWorkout(workout: WorkoutEntity) {
        workoutDao.updateWorkout(workout)
    }

    suspend fun deleteWorkout(workout: WorkoutEntity) {
        database.withWriteTransaction {
            workoutSetDao.deleteSetsForWorkout(workout.id)
            workoutDao.deleteWorkout(workout)
        }
    }
}

