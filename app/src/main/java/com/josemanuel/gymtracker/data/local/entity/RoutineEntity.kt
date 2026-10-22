package com.josemanuel.gymtracker.data.local.entity

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "routine")
data class RoutineEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val name: String,

)
