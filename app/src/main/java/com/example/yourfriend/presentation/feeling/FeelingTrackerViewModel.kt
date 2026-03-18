package com.example.yourfriend.presentation.feeling

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.yourfriend.domain.model.DefaultFeelingOptions
import com.example.yourfriend.domain.model.FeelingEntry
import com.example.yourfriend.domain.model.FeelingOption
import com.example.yourfriend.domain.usecase.ObserveMonthlyFeelingsUseCase
import com.example.yourfriend.domain.usecase.SaveFeelingForDateUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

class FeelingTrackerViewModel(
    private val saveFeelingForDate: SaveFeelingForDateUseCase,
    private val observeMonthlyFeelings: ObserveMonthlyFeelingsUseCase
) : ViewModel() {

    private val today = LocalDate.now()
    private var monthlyObserverJob: Job? = null
    private val _events = MutableSharedFlow<FeelingTrackerEvent>()
    val events: SharedFlow<FeelingTrackerEvent> = _events.asSharedFlow()

    private val _uiState = MutableStateFlow(
        FeelingTrackerUiState(
            today = today,
            selectedDate = today,
            displayedMonth = YearMonth.now(),
            feelingOptions = DefaultFeelingOptions
        )
    )
    val uiState: StateFlow<FeelingTrackerUiState> = _uiState.asStateFlow()

    init {
        observeMonth(_uiState.value.displayedMonth)
    }

    fun onPreviousMonth() {
        val previous = _uiState.value.displayedMonth.minusMonths(1)
        _uiState.update { it.copy(displayedMonth = previous) }
        observeMonth(previous)
    }

    fun onNextMonth() {
        val currentMonth = YearMonth.from(today)
        val next = _uiState.value.displayedMonth.plusMonths(1)
        if (next.isAfter(currentMonth)) return

        _uiState.update { it.copy(displayedMonth = next) }
        observeMonth(next)
    }

    fun onDateSelected(date: LocalDate) {
        if (observeMonthlyFeelings.isFutureDate(date, today)) return

        _uiState.update { state ->
            state.copy(
                selectedDate = date,
                selectedFeelingId = state.monthlyEntries[date]?.feelingId,
                statusMessage = null
            )
        }
    }

    fun onFeelingSelected(option: FeelingOption) {
        _uiState.update {
            it.copy(
                selectedFeelingId = option.id,
                statusMessage = null
            )
        }
    }

    fun saveSelectedFeeling() {
        val currentState = _uiState.value
        val selectedOption = currentState.feelingOptions.firstOrNull { it.id == currentState.selectedFeelingId } ?: return
        if (observeMonthlyFeelings.isFutureDate(currentState.selectedDate, today)) return

        viewModelScope.launch {
            saveFeelingForDate(
                FeelingEntry(
                    date = currentState.selectedDate.toString(),
                    feelingId = selectedOption.id,
                    label = selectedOption.label,
                    emoji = selectedOption.emoji
                )
            )
            _uiState.update {
                it.copy(statusMessage = "Feeling saved for ${currentState.selectedDate}")
            }
            _events.emit(FeelingTrackerEvent.Saved)
        }
    }

    private fun observeMonth(month: YearMonth) {
        monthlyObserverJob?.cancel()
        monthlyObserverJob = viewModelScope.launch {
            observeMonthlyFeelings(month).collect { monthlyEntries ->
                val mapped = monthlyEntries.associateBy { LocalDate.parse(it.date) }
                _uiState.update { state ->
                    state.copy(
                        monthlyEntries = mapped,
                        selectedFeelingId = mapped[state.selectedDate]?.feelingId ?: state.selectedFeelingId
                    )
                }
            }
        }
    }
}

data class FeelingTrackerUiState(
    val today: LocalDate,
    val selectedDate: LocalDate,
    val displayedMonth: YearMonth,
    val feelingOptions: List<FeelingOption>,
    val selectedFeelingId: String? = null,
    val monthlyEntries: Map<LocalDate, FeelingEntry> = emptyMap(),
    val statusMessage: String? = null
)

sealed interface FeelingTrackerEvent {
    data object Saved : FeelingTrackerEvent
}
