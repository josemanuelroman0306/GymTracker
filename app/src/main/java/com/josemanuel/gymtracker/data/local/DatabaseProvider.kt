package com.josemanuel.gymtracker.data.local

import android.content.Context
import androidx.room3.Room

object DatabaseProvider {

    @Volatile
    private var INSTANCE: GymTrackerDatabase? = null

    fun getDatabase(context: Context): GymTrackerDatabase {
        return INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(
                context.applicationContext,
                GymTrackerDatabase::class.java,
                "gymtracker_database"
            )
                .fallbackToDestructiveMigration(true)
                .build()
                .also { database ->
                    INSTANCE = database
                }
        }
    }
}

