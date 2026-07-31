package com.autonomy.launcher.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters

class Converters {
    @TypeConverter
    fun fromUsageEventType(value: UsageEventType): String {
        return value.name
    }

    @TypeConverter
    fun toUsageEventType(value: String): UsageEventType {
        return UsageEventType.valueOf(value)
    }
}

@Database(entities = [UsageEvent::class], version = 1, exportSchema = false)
@TypeConverters(Converters::class)
abstract class AutonomyDatabase : RoomDatabase() {
    abstract fun usageEventDao(): UsageEventDao

    companion object {
        @Volatile
        private var INSTANCE: AutonomyDatabase? = null

        fun getInstance(context: Context): AutonomyDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AutonomyDatabase::class.java,
                    "autonomy_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
