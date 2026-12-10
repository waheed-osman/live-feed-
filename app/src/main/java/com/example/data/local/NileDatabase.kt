package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.ChannelEntity

@Database(
    entities = [ChannelEntity::class],
    version = 1,
    exportSchema = false
)
abstract class NileDatabase : RoomDatabase() {
    abstract fun channelDao(): ChannelDao

    companion object {
        @Volatile
        private var INSTANCE: NileDatabase? = null

        fun getInstance(context: Context): NileDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NileDatabase::class.java,
                    "nile_live_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
