package com.oglcnkrty.core.remote.di

import com.oglcnkrty.core.remote.BuildConfig
import com.oglcnkrty.core.remote.NewsApiConfig
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import kotlinx.serialization.json.Json
import org.koin.dsl.module

val remoteModule = module {
    single {
        HttpClient(OkHttp) {
            install(HttpTimeout) {
                connectTimeoutMillis = 10_000
                requestTimeoutMillis = 20_000
            }
        }
    }
    single {
        Json {
            ignoreUnknownKeys = true
            coerceInputValues = true
        }
    }
    single { NewsApiConfig(apiKey = BuildConfig.GNEWS_API_KEY) }
}
