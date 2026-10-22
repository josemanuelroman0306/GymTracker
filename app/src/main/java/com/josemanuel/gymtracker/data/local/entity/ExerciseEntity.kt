
package com.josemanuel.gymtracker.data.local.entity

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "exercises")
data class ExerciseEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val name: String,

    val muscleGroup: String,

    val isCustom: Boolean,

    val isActive: Boolean = true
)

