package com.example.yourfriend.feeling

import com.example.yourfriend.domain.usecase.ObserveMonthlyFeelingsUseCase
import com.example.yourfriend.domain.usecase.SaveFeelingForDateUseCase
import com.example.yourfriend.presentation.feeling.FeelingTrackerViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FeelingTrackerViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `save flow writes selected feeling for selected date`() = runTest {
        val repository = InMemoryFeelingRepository()
        val viewModel = FeelingTrackerViewModel(
            saveFeelingForDate = SaveFeelingForDateUseCase(repository),
            observeMonthlyFeelings = ObserveMonthlyFeelingsUseCase(repository)
        )

        val option = viewModel.uiState.value.feelingOptions.first()
        viewModel.onFeelingSelected(option)
        viewModel.saveSelectedFeeling()
        advanceUntilIdle()

        val entries = repository.currentEntries()
        assertEquals(1, entries.size)
        assertEquals(option.id, entries.first().feelingId)
        assertNotNull(viewModel.uiState.value.statusMessage)
        assertTrue(viewModel.uiState.value.statusMessage!!.contains("Feeling saved"))
    }
}
