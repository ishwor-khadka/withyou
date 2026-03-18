package com.example.yourfriend.domain.usecase

import com.example.yourfriend.domain.model.FeelingEntry
import com.example.yourfriend.domain.repository.FeelingRepository

class SaveFeelingForDateUseCase(
    private val repository: FeelingRepository
) {
    suspend operator fun invoke(entry: FeelingEntry) {
        repository.saveFeeling(entry)
    }
}
