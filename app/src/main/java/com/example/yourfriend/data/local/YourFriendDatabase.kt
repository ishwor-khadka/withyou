package com.example.yourfriend.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [FeelingEntryEntity::class],
    version = 1,
    exportSchema = false
)
abstract class YourFriendDatabase : RoomDatabase() {
    abstract fun feelingDao(): FeelingDao
}
