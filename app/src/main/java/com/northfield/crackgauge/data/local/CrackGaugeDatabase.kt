package com.northfield.crackgauge.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        PropertyEntity::class,
        DefectEntity::class,
        DefectRevisionEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class CrackGaugeDatabase : RoomDatabase() {
    abstract fun crackGaugeDao(): CrackGaugeDao

    companion object {
        @Volatile
        private var instance: CrackGaugeDatabase? = null

        fun getInstance(context: Context): CrackGaugeDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    CrackGaugeDatabase::class.java,
                    "crack_gauge.db",
                ).build().also { instance = it }
            }
        }
    }
}
