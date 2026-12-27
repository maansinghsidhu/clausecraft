package com.northfield.clausecraft.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [ContractEntity::class, ClauseFindingEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class ClauseCraftDatabase : RoomDatabase() {
    abstract fun contractDao(): ContractDao

    companion object {
        @Volatile
        private var instance: ClauseCraftDatabase? = null

        fun getInstance(context: Context): ClauseCraftDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    ClauseCraftDatabase::class.java,
                    "clausecraft.db",
                ).build().also { instance = it }
            }
        }
    }
}
