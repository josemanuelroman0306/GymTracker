package com.josemanuel.gymtracker.data.local.dao

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Update
import com.josemanuel.gymtracker.data.local.entity.WorkoutEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutDao {

    @Query("SELECT * FROM workout ORDER BY startTime DESC")
    fun getAllWorkouts(): Flow<List<WorkoutEntity>>

    @Query("SELECT * FROM workout WHERE id = :workoutId LIMIT 1")
    suspend fun getWorkoutById(workoutId: Int): WorkoutEntity?

    @Query(
        """
        SELECT * FROM workout
        WHERE routineId = :routineId
        ORDER BY startTime DESC
        """
    )
    fun getWorkoutsForRoutine(
        routineId: Int
    ): Flow<List<WorkoutEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertWorkout(workout: WorkoutEntity): Long

    @Update
    suspend fun updateWorkout(workout: WorkoutEntity)

    @Delete
    suspend fun deleteWorkout(workout: WorkoutEntity)
}
