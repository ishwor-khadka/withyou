package com.example.yourfriend.di

import androidx.room.Room
import com.example.yourfriend.data.FeelingRepositoryImpl
import com.example.yourfriend.data.local.YourFriendDatabase
import com.example.yourfriend.domain.repository.FeelingRepository
import com.example.yourfriend.domain.usecase.ObserveMonthlyFeelingsUseCase
import com.example.yourfriend.domain.usecase.SaveFeelingForDateUseCase
import com.example.yourfriend.presentation.feeling.FeelingTrackerViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

private const val DATABASE_NAME = "yourfriend.db"

val dataModule = module {
    single {
        Room.databaseBuilder(
            androidContext(),
            YourFriendDatabase::class.java,
            DATABASE_NAME
        ).build()
    }
    single { get<YourFriendDatabase>().feelingDao() }
    single<FeelingRepository> { FeelingRepositoryImpl(get()) }
}

val domainModule = module {
    factory { SaveFeelingForDateUseCase(get()) }
    factory { ObserveMonthlyFeelingsUseCase(get()) }
}

val presentationModule = module {
    viewModelOf(::FeelingTrackerViewModel)
}
