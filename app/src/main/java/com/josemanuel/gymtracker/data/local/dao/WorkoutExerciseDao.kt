package com.josemanuel.gymtracker.data.local.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import com.josemanuel.gymtracker.data.local.entity.WorkoutExerciseEntity

@Dao
interface WorkoutExerciseDao {

    @Query(
        """
        SELECT * FROM workout_exercise
        WHERE workoutId = :workoutId
        ORDER BY position
        """
    )
    suspend fun getExercisesForWorkout(
        workoutId: Int
    ): List<WorkoutExerciseEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertWorkoutExercises(
        exercises: List<WorkoutExerciseEntity>
    )

    @Query(
        """
        DELETE FROM workout_exercise
        WHERE workoutId = :workoutId
        """
    )
    suspend fun deleteExercisesForWorkout(
        workoutId: Int
    )
}
