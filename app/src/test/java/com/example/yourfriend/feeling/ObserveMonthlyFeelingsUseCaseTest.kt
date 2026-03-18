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
class ObserveMonthlyFeelingsUseCaseTest {

    private val repository = InMemoryFeelingRepository()
    private val saveUseCase = SaveFeelingForDateUseCase(repository)
    private val observeUseCase = ObserveMonthlyFeelingsUseCase(repository)

    @Test
    fun `observe month returns only entries from requested month`() = runTest {
        saveUseCase(FeelingEntry("2026-02-28", "sad", "Sad", "😢"))
        saveUseCase(FeelingEntry("2026-03-01", "happy", "Happy", "😄"))
        saveUseCase(FeelingEntry("2026-03-17", "grateful", "Grateful", "🙏"))
        saveUseCase(FeelingEntry("2026-04-01", "calm", "Calm", "😌"))

        val entries = observeUseCase(YearMonth.of(2026, 3)).first()

        assertEquals(2, entries.size)
        assertEquals(listOf("2026-03-01", "2026-03-17"), entries.map { it.date })
    }
}
