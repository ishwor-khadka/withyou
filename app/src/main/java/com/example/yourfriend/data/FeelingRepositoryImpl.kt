package com.example.yourfriend.data

import com.example.yourfriend.data.local.FeelingDao
import com.example.yourfriend.data.local.FeelingEntryEntity
import com.example.yourfriend.domain.model.FeelingEntry
import com.example.yourfriend.domain.repository.FeelingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FeelingRepositoryImpl(
    private val feelingDao: FeelingDao
) : FeelingRepository {
    override suspend fun saveFeeling(entry: FeelingEntry) {
        feelingDao.upsert(
            FeelingEntryEntity(
                date = entry.date,
                feelingId = entry.feelingId,
                label = entry.label,
                emoji = entry.emoji
            )
        )
    }

    override fun observeFeelingsForMonth(monthStart: String, monthEnd: String): Flow<List<FeelingEntry>> {
        return feelingDao.observeForMonth(monthStart, monthEnd).map { entries ->
            entries.map {
                FeelingEntry(
                    date = it.date,
                    feelingId = it.feelingId,
                    label = it.label,
                    emoji = it.emoji
                )
            }
        }
    }
}
