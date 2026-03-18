package com.example.yourfriend.domain.usecase

import com.example.yourfriend.domain.model.FeelingEntry
import com.example.yourfriend.domain.repository.FeelingRepository
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.YearMonth

class ObserveMonthlyFeelingsUseCase(
    private val repository: FeelingRepository
) {
    operator fun invoke(month: YearMonth): Flow<List<FeelingEntry>> {
        val start = month.atDay(1).toString()
        val end = month.atEndOfMonth().toString()
        return repository.observeFeelingsForMonth(start, end)
    }

    fun isFutureDate(date: LocalDate, today: LocalDate = LocalDate.now()): Boolean = date.isAfter(today)
}
