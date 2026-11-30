package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserProfileEntity::class,
        WeightLogEntity::class,
        WorkoutSessionEntity::class,
        DailyActivityEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class StrideDatabase : RoomDatabase() {
    abstract fun strideDao(): StrideDao

    companion object {
        @Volatile
        private var INSTANCE: StrideDatabase? = null

        fun getInstance(context: Context): StrideDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    StrideDatabase::class.java,
                    "stride200.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
