package com.example.yourfriend.domain.repository

import com.example.yourfriend.domain.model.FeelingEntry
import kotlinx.coroutines.flow.Flow

interface FeelingRepository {
    suspend fun saveFeeling(entry: FeelingEntry)
    fun observeFeelingsForMonth(monthStart: String, monthEnd: String): Flow<List<FeelingEntry>>
}
