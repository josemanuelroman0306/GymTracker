package com.josemanuel.gymtracker.data.local

import androidx.room3.Database
import androidx.room3.RoomDatabase
import com.josemanuel.gymtracker.data.local.dao.ExerciseDao
import com.josemanuel.gymtracker.data.local.dao.RoutineDao
import com.josemanuel.gymtracker.data.local.dao.RoutineExerciseDao
import com.josemanuel.gymtracker.data.local.dao.WorkoutDao
import com.josemanuel.gymtracker.data.local.dao.WorkoutSetDao
import com.josemanuel.gymtracker.data.local.dao.WorkoutExerciseDao
import com.josemanuel.gymtracker.data.local.entity.ExerciseEntity
import com.josemanuel.gymtracker.data.local.entity.RoutineEntity
import com.josemanuel.gymtracker.data.local.entity.RoutineExerciseEntity
import com.josemanuel.gymtracker.data.local.entity.WorkoutEntity
import com.josemanuel.gymtracker.data.local.entity.WorkoutSetEntity
import com.josemanuel.gymtracker.data.local.entity.WorkoutExerciseEntity

@Database(
    entities = [
        ExerciseEntity::class,
        RoutineEntity::class,
        RoutineExerciseEntity::class,
        WorkoutEntity::class,
        WorkoutExerciseEntity::class,
        WorkoutSetEntity::class
    ],
    version = 3,
    exportSchema = true
)
abstract class GymTrackerDatabase : RoomDatabase() {

    abstract fun exerciseDao(): ExerciseDao

    abstract fun routineDao(): RoutineDao

    abstract fun routineExerciseDao(): RoutineExerciseDao

    abstract fun workoutDao(): WorkoutDao

    abstract fun workoutExerciseDao(): WorkoutExerciseDao

    abstract fun workoutSetDao(): WorkoutSetDao
}

