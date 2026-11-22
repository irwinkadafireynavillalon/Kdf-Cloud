package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [SystemAuditLogEntity::class], version = 1, exportSchema = false)
abstract class HyperLuxDatabase : RoomDatabase() {

    abstract fun systemAuditLogDao(): SystemAuditLogDao

    companion object {
        @Volatile
        private var INSTANCE: HyperLuxDatabase? = null

        fun getInstance(context: Context): HyperLuxDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    HyperLuxDatabase::class.java,
                    "hyperlux_sentinel_database.db"
                ).fallbackToDestructiveMigration(true).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
