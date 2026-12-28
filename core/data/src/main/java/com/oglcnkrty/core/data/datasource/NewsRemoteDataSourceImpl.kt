package com.oglcnkrty.core.data.datasource

import com.oglcnkrty.core.common.error.AppException
import com.oglcnkrty.core.data.mapper.toArticle
import com.oglcnkrty.core.data.model.HeadlinesResponse
import com.oglcnkrty.core.domain.model.Article
import com.oglcnkrty.core.domain.model.NewsCategory
import com.oglcnkrty.core.remote.NewsApiConfig
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import java.util.Locale
import kotlinx.serialization.json.Json

/** Uses the GNews API (https://gnews.io/docs). */
class NewsRemoteDataSourceImpl(
    private val restApi: HttpClient,
    private val json: Json,
    private val config: NewsApiConfig
) : NewsRemoteDataSource {

    override suspend fun getHeadlines(category: NewsCategory): List<Article> {
        if (config.apiKey.isBlank()) throw AppException.MissingApiKey()

        val turkish = Locale.getDefault().language == "tr"
        return remoteCall {
            val response = restApi.get("$BASE_URL/top-headlines") {
                parameter("category", category.name.lowercase(Locale.ROOT))
                parameter("lang", if (turkish) "tr" else "en")
                parameter("country", if (turkish) "tr" else "us")
                parameter("max", PAGE_SIZE)
                parameter("apikey", config.apiKey)
            }
            when {
                response.status.isSuccess() ->
                    json.decodeFromString<HeadlinesResponse>(response.bodyAsText())
                        .articles.map { it.toArticle() }
                // GNews answers 400 for a malformed key and 401 for an unknown one.
                response.status.value == 400 || response.status.value == 401 ->
                    throw AppException.InvalidApiKey()
                // 403: daily quota used up, 429: too many requests at once.
                response.status.value == 403 || response.status.value == 429 ->
                    throw AppException.QuotaExceeded()
                else -> throw AppException.Server()
            }
        }
    }

    private companion object {
        const val BASE_URL = "https://gnews.io/api/v4"
        const val PAGE_SIZE = 10 // the most the free plan returns
    }
}
