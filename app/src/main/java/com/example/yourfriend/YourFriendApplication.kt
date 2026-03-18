package com.example.yourfriend

import android.app.Application
import com.example.yourfriend.di.dataModule
import com.example.yourfriend.di.domainModule
import com.example.yourfriend.di.presentationModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class YourFriendApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@YourFriendApplication)
            modules(
                dataModule,
                domainModule,
                presentationModule
            )
        }
    }
}
