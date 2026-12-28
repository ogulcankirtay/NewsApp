package com.oglcnkrty.core.local.di

import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.room.Room
import com.oglcnkrty.core.local.news.NewsDatabase
import com.oglcnkrty.core.local.session.SessionStore
import com.oglcnkrty.core.local.session.SessionStoreImpl
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val localModule = module {
    single { Room.databaseBuilder(androidContext(), NewsDatabase::class.java, "news.db").build() }
    single { get<NewsDatabase>().articleDao() }
    single {
        val context = androidContext()
        PreferenceDataStoreFactory.create(
            corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
            produceFile = { context.preferencesDataStoreFile("session") }
        )
    }
    single<SessionStore> { SessionStoreImpl(get()) }
}
