package com.example.yourfriend.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "feeling_entries")
data class FeelingEntryEntity(
    @PrimaryKey
    val date: String,
    val feelingId: String,
    val label: String,
    val emoji: String
)
