package com.josemanuel.gymtracker.data.local

import androidx.room3.Database
import androidx.room3.RoomDatabase
import com.josemanuel.gymtracker.data.local.dao.ExerciseDao
import com.josemanuel.gymtracker.data.local.dao.RoutineDao
import com.josemanuel.gymtracker.data.local.dao.RoutineExerciseDao
import com.josemanuel.gymtracker.data.local.dao.WorkoutDao
import com.josemanuel.gymtracker.data.local.dao.WorkoutSetDao
import com.josemanuel.gymtracker.data.local.entity.ExerciseEntity
import com.josemanuel.gymtracker.data.local.entity.RoutineEntity
import com.josemanuel.gymtracker.data.local.entity.RoutineExerciseEntity
import com.josemanuel.gymtracker.data.local.entity.WorkoutEntity
import com.josemanuel.gymtracker.data.local.entity.WorkoutSetEntity

@Database(
    entities = [
        ExerciseEntity::class,
        RoutineEntity::class,
        RoutineExerciseEntity::class,
        WorkoutEntity::class,
        WorkoutSetEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class GymTrackerDatabase : RoomDatabase() {

    abstract fun exerciseDao(): ExerciseDao

    abstract fun routineDao(): RoutineDao

    abstract fun routineExerciseDao(): RoutineExerciseDao

    abstract fun workoutDao(): WorkoutDao

    abstract fun workoutSetDao(): WorkoutSetDao
}

