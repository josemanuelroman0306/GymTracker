
package com.josemanuel.gymtracker.data.local.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Update
import com.josemanuel.gymtracker.data.local.entity.WorkoutSetEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutSetDao {

    @Query(
        """
        SELECT * FROM workout_set
        WHERE workoutId = :workoutId
        ORDER BY exerciseId, setNumber
        """
    )
    fun getSetsForWorkout(
        workoutId: Int
    ): Flow<List<WorkoutSetEntity>>

    @Query(
        """
        SELECT * FROM workout_set
        WHERE workoutId = :workoutId
        AND exerciseId = :exerciseId
        ORDER BY setNumber
        """
    )
    fun getSetsForExercise(
        workoutId: Int,
        exerciseId: Int
    ): Flow<List<WorkoutSetEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertWorkoutSet(
        workoutSet: WorkoutSetEntity
    ): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertWorkoutSets(
        workoutSets: List<WorkoutSetEntity>
    )

    @Update
    suspend fun updateWorkoutSet(
        workoutSet: WorkoutSetEntity
    )

    @Query(
        """
        DELETE FROM workout_set
        WHERE id = :setId
        """
    )
    suspend fun deleteWorkoutSet(setId: Int)

    @Query(
        """
        DELETE FROM workout_set
        WHERE workoutId = :workoutId
        """
    )
    suspend fun deleteSetsForWorkout(workoutId: Int)
}
