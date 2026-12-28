package com.oglcnkrty.newsapp

import android.app.Application
import com.oglcnkrty.core.data.di.dataModule
import com.oglcnkrty.core.local.di.localModule
import com.oglcnkrty.core.remote.di.remoteModule
import com.oglcnkrty.feature.auth.di.authModule
import com.oglcnkrty.feature.home.di.homeModule
import com.oglcnkrty.feature.profile.di.profileModule
import com.oglcnkrty.newsapp.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class NewsApp : Application() {
    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidLogger()
            androidContext(this@NewsApp)
            modules(
                remoteModule,
                localModule,
                dataModule,
                authModule,
                homeModule,
                profileModule,
                appModule
            )
        }
    }
}
