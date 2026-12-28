package com.oglcnkrty.core.data.di

import com.oglcnkrty.core.data.datasource.UserRemoteDataSource
import com.oglcnkrty.core.data.datasource.UserRemoteDataSourceImpl
import com.oglcnkrty.core.data.repository.UserRepositoryImpl
import com.oglcnkrty.core.domain.repository.UserRepository
import org.koin.dsl.module

val dataModule = module {
    single<UserRemoteDataSource> { UserRemoteDataSourceImpl(get(), get()) }
    single<UserRepository> { UserRepositoryImpl(get()) }
}
