package com.example.yourfriend.feeling

import com.example.yourfriend.domain.model.FeelingEntry
import com.example.yourfriend.domain.usecase.ObserveMonthlyFeelingsUseCase
import com.example.yourfriend.domain.usecase.SaveFeelingForDateUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.YearMonth

@OptIn(ExperimentalCoroutinesApi::class)
class SaveFeelingForDateUseCaseTest {

    private val repository = InMemoryFeelingRepository()
    private val saveUseCase = SaveFeelingForDateUseCase(repository)
    private val observeUseCase = ObserveMonthlyFeelingsUseCase(repository)

    @Test
    fun `save on same date updates existing entry instead of duplicating`() = runTest {
        saveUseCase(
            FeelingEntry(
                date = "2026-03-10",
                feelingId = "happy",
                label = "Happy",
                emoji = "😄"
            )
        )
        saveUseCase(
            FeelingEntry(
                date = "2026-03-10",
                feelingId = "calm",
                label = "Calm",
                emoji = "😌"
            )
        )

        val entries = observeUseCase(YearMonth.of(2026, 3)).first()

        assertEquals(1, entries.size)
        assertEquals("calm", entries.first().feelingId)
        assertEquals("😌", entries.first().emoji)
    }
}
