package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        TrustedZoneEntity::class,
        LockWidgetEntity::class,
        UnlockEventEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SukoonDatabase : RoomDatabase() {
    abstract fun trustedZoneDao(): TrustedZoneDao
    abstract fun lockWidgetDao(): LockWidgetDao
    abstract fun unlockEventDao(): UnlockEventDao

    companion object {
        @Volatile
        private var INSTANCE: SukoonDatabase? = null

        fun getInstance(context: Context): SukoonDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SukoonDatabase::class.java,
                    "sukoon_lock.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
