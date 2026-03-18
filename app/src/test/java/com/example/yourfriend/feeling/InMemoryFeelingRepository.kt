package com.example.yourfriend.feeling

import com.example.yourfriend.domain.model.FeelingEntry
import com.example.yourfriend.domain.repository.FeelingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class InMemoryFeelingRepository : FeelingRepository {
    private val entries = MutableStateFlow<Map<String, FeelingEntry>>(emptyMap())

    override suspend fun saveFeeling(entry: FeelingEntry) {
        entries.value = entries.value.toMutableMap().apply {
            this[entry.date] = entry
        }
    }

    override fun observeFeelingsForMonth(monthStart: String, monthEnd: String): Flow<List<FeelingEntry>> {
        return entries.map { allEntries ->
            allEntries.values
                .filter { it.date in monthStart..monthEnd }
                .sortedBy { it.date }
        }
    }

    fun currentEntries(): List<FeelingEntry> = entries.value.values.sortedBy { it.date }
}
