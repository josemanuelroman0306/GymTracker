
package com.josemanuel.gymtracker.data.local.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import com.josemanuel.gymtracker.data.local.entity.RoutineExerciseEntity
import kotlinx.coroutines.flow.Flow


@Dao
interface RoutineExerciseDao {

    @Query(
        """
        SELECT * FROM routine_exercises
        WHERE routineId = :routineId
        ORDER BY position
        """
    )
    fun getExercisesForRoutine(
        routineId: Int
    ): Flow<List<RoutineExerciseEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertRoutineExercise(
        routineExercise: RoutineExerciseEntity
    ): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertRoutineExercises(
        routineExercises: List<RoutineExerciseEntity>
    )

    @Query(
        """
        DELETE FROM routine_exercises
        WHERE routineId = :routineId
        AND exerciseId = :exerciseId
        """
    )
    suspend fun removeExerciseFromRoutine(
        routineId: Int,
        exerciseId: Int
    )

    @Query(
        """
        DELETE FROM routine_exercises
        WHERE routineId = :routineId
        """
    )
    suspend fun removeAllExercisesFromRoutine(
        routineId: Int
    )

    @Query(
        """
        UPDATE routine_exercises
        SET position = :position
        WHERE id = :routineExerciseId
        """
    )
    suspend fun updatePosition(
        routineExerciseId: Int,
        position: Int
    )


    @Query(
        """
    SELECT exercises.*
    FROM exercises
    INNER JOIN routine_exercises
        ON exercises.id = routine_exercises.exerciseId
    WHERE routine_exercises.routineId = :routineId
      AND exercises.isActive = 1
    ORDER BY routine_exercises.position
    """
    )
    fun getExerciseEntitiesForRoutine(
        routineId: Int
    ): Flow<List<com.josemanuel.gymtracker.data.local.entity.ExerciseEntity>>

    @Query(
        """
    SELECT
        routine.id AS routineId,
        routine.name AS routineName,
        exercises.id AS exerciseId,
        exercises.name AS exerciseName,
        exercises.muscleGroup AS muscleGroup,
        routine_exercises.position AS position
    FROM routine
    LEFT JOIN routine_exercises
        ON routine.id = routine_exercises.routineId
    LEFT JOIN exercises
        ON exercises.id = routine_exercises.exerciseId
        AND exercises.isActive = 1
    ORDER BY routine.name, routine_exercises.position
    """
    )
    fun getAllRoutinesWithExercises(): Flow<List<RoutineWithExerciseRow>>

    @Query(
        """
    UPDATE routine_exercises
    SET position = :position
    WHERE routineId = :routineId
      AND exerciseId = :exerciseId
    """
    )
    suspend fun updateExercisePosition(
        routineId: Int,
        exerciseId: Int,
        position: Int
    )

}
