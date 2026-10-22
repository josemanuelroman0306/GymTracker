
package com.josemanuel.gymtracker.data.repository

import com.josemanuel.gymtracker.data.local.dao.RoutineDao
import com.josemanuel.gymtracker.data.local.dao.RoutineExerciseDao
import com.josemanuel.gymtracker.data.local.entity.RoutineEntity
import com.josemanuel.gymtracker.data.local.entity.RoutineExerciseEntity
import kotlinx.coroutines.flow.Flow
import com.josemanuel.gymtracker.domain.model.Exercise
import kotlinx.coroutines.flow.map
import com.josemanuel.gymtracker.domain.model.Routine
import com.josemanuel.gymtracker.domain.model.WorkoutExercise
import kotlinx.coroutines.flow.combine

class RoutineRepository(
    private val routineDao: RoutineDao,
    private val routineExerciseDao: RoutineExerciseDao
) {

    fun getAllRoutines(): Flow<List<RoutineEntity>> {
        return routineDao.getAllRoutines()
    }

    fun getExercisesForRoutine(
        routineId: Int
    ): Flow<List<Exercise>> {
        return routineExerciseDao
            .getExerciseEntitiesForRoutine(routineId)
            .map { entities ->
                entities.map { entity ->
                    Exercise(
                        id = entity.id,
                        name = entity.name,
                        muscleGroup = entity.muscleGroup
                    )
                }
            }
    }

    fun getRoutinesWithExercises(): Flow<List<Routine>> {
        return routineExerciseDao.getAllRoutinesWithExercises().map { rows ->
            rows.groupBy { it.routineId }.map { (_, routineRows) ->

                val firstRow = routineRows.first()

                val exercises = routineRows
                    .mapNotNull { row ->
                        val exerciseId = row.exerciseId
                        val exerciseName = row.exerciseName

                        if (exerciseId != null && exerciseName != null) {
                            WorkoutExercise(
                                name = exerciseName,
                                sets = emptyList(),
                                exerciseId = exerciseId
                            )
                        } else {
                            null
                        }
                    }
                    .mapIndexed { index, exercise ->
                        exercise.copy(id = index + 1)
                    }

                Routine(
                    id = firstRow.routineId,
                    name = firstRow.routineName,
                    exercises = exercises
                )
            }
        }
    }


    suspend fun addRoutine(name: String): Long {
        return routineDao.insertRoutine(
            RoutineEntity(name = name)
        )
    }

    suspend fun updateRoutine(routine: RoutineEntity) {
        routineDao.updateRoutine(routine)
    }

    suspend fun deleteRoutine(routine: RoutineEntity) {
        routineDao.deleteRoutine(routine)
    }

    suspend fun addExerciseToRoutine(
        routineId: Int,
        exerciseId: Int,
        position: Int
    ) {
        routineExerciseDao.insertRoutineExercise(
            RoutineExerciseEntity(
                routineId = routineId,
                exerciseId = exerciseId,
                position = position
            )
        )
    }

    suspend fun removeExerciseFromRoutine(
        routineId: Int,
        exerciseId: Int
    ) {
        routineExerciseDao.removeExerciseFromRoutine(
            routineId = routineId,
            exerciseId = exerciseId
        )
    }

    suspend fun removeAllExercisesFromRoutine(routineId: Int) {
        routineExerciseDao.removeAllExercisesFromRoutine(routineId)
    }

    suspend fun updateExercisePosition(
        routineId: Int,
        exerciseId: Int,
        position: Int
    ) {
        routineExerciseDao.updateExercisePosition(
            routineId = routineId,
            exerciseId = exerciseId,
            position = position
        )
    }

    suspend fun updateRoutineExerciseOrder(
        routineId: Int,
        exerciseIds: List<Int>
    ) {
        exerciseIds.forEachIndexed { index, exerciseId ->
            routineExerciseDao.updateExercisePosition(
                routineId = routineId,
                exerciseId = exerciseId,
                position = index
            )
        }
    }

}

