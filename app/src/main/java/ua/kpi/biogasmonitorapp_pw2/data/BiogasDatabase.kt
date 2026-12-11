package ua.kpi.biogasmonitorapp_pw2.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [ReactorEntity::class],
    version = 1,
    exportSchema = false
)
abstract class BiogasDatabase : RoomDatabase() {
    abstract fun reactorDao(): ReactorDao

    companion object {
        @Volatile
        private var INSTANCE: BiogasDatabase? = null

        fun getInstance(context: Context): BiogasDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    BiogasDatabase::class.java,
                    "biogas_monitor_pw2.db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}