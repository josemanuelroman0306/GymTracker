
package com.josemanuel.gymtracker.data.local.entity

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

@Entity(
    tableName = "workout",
    foreignKeys = [
        ForeignKey(
            entity = RoutineEntity::class,
            parentColumns = ["id"],
            childColumns = ["routineId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index("routineId")
    ]
)
data class WorkoutEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val routineId: Int?,

    val startTime: Long,

    val endTime: Long,

    val isCompleted: Boolean = true
)
