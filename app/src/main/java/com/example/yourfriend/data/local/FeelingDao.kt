package com.example.yourfriend.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FeelingDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: FeelingEntryEntity)

    @Query("SELECT * FROM feeling_entries WHERE date BETWEEN :monthStart AND :monthEnd ORDER BY date ASC")
    fun observeForMonth(monthStart: String, monthEnd: String): Flow<List<FeelingEntryEntity>>
}
