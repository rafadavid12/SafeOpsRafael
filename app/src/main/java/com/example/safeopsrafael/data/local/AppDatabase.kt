package com.example.safeopsrafael.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.safeopsrafael.data.local.dao.IncidenceDao
import com.example.safeopsrafael.data.local.entity.IncidenceEntity

@Database(entities = [IncidenceEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun incidenceDao(): IncidenceDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "safeops_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}