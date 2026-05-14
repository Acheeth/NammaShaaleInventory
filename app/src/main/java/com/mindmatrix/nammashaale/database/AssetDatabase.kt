package com.mindmatrix.nammashaale.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.mindmatrix.nammashaale.data.Asset

@Database(entities = [Asset::class], version = 2)
abstract class AssetDatabase : RoomDatabase() {

    abstract fun assetDao(): AssetDao

    companion object {

        @Volatile
        private var INSTANCE: AssetDatabase? = null

        fun getDatabase(context: Context): AssetDatabase {

            return INSTANCE ?: synchronized(this) {

                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AssetDatabase::class.java,
                    "asset_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()

                INSTANCE = instance

                instance
            }
        }
    }
}