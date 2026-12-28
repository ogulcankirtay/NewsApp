package com.oglcnkrty.core.data.datasource

import com.oglcnkrty.core.common.error.AppException
import com.oglcnkrty.core.domain.model.Article
import com.oglcnkrty.core.domain.model.NewsCategory
import com.oglcnkrty.core.remote.NewsApiConfig
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpStatusCode
import java.util.Locale
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class NewsRemoteDataSourceImplTest {

    private val originalLocale = Locale.getDefault()
    private val json = Json { ignoreUnknownKeys = true }

    private fun source(engine: MockEngine, apiKey: String = "key") =
        NewsRemoteDataSourceImpl(HttpClient(engine), json, NewsApiConfig(apiKey))

    @After
    fun restoreLocale() = Locale.setDefault(originalLocale)

    @Test
    fun `reads articles and tolerates missing fields`() = runTest {
        val engine = MockEngine {
            respond(
                """{"totalArticles":2,"articles":[
                {"id":"a","title":"First","description":"Desc","content":"Body... [1234 chars]",
                 "url":"https://news/1","image":"https://img/1","publishedAt":"2026-12-28T10:00:00Z",
                 "source":{"id":"s","name":"Source","url":"https://news"}},
                {"title":"Second","description":null,"content":null,"url":"https://news/2",
                 "image":null,"publishedAt":"not a date","source":{"name":"Other"}}]}"""
            )
        }

        assertEquals(
            listOf(
                Article("https://news/1", "First", "Desc", "Body...", "https://img/1", "Source", 1798452000000),
                Article("https://news/2", "Second", "", "", null, "Other", 0)
            ),
            source(engine).getHeadlines(NewsCategory.GENERAL)
        )
    }

    @Test
    fun `asks for Turkish news on a Turkish device`() = runTest {
        // Turkish lowercases I to a dotless i, which must not leak into the category name.
        Locale.setDefault(Locale.forLanguageTag("tr-TR"))
        val engine = MockEngine { respond("""{"articles":[]}""") }

        source(engine).getHeadlines(NewsCategory.SCIENCE)

        val parameters = engine.requestHistory.single().url.parameters
        assertEquals("science", parameters["category"])
        assertEquals("tr", parameters["lang"])
        assertEquals("tr", parameters["country"])
        assertEquals("key", parameters["apikey"])
    }

    @Test
    fun `asks for US news on other devices`() = runTest {
        Locale.setDefault(Locale.GERMANY)
        val engine = MockEngine { respond("""{"articles":[]}""") }

        source(engine).getHeadlines(NewsCategory.WORLD)

        assertEquals("en", engine.requestHistory.single().url.parameters["lang"])
        assertEquals("us", engine.requestHistory.single().url.parameters["country"])
    }

    @Test
    fun `without a key no request is sent`() {
        val engine = MockEngine { respond("{}") }
        assertThrows(AppException.MissingApiKey::class.java) {
            runBlocking { source(engine, apiKey = "").getHeadlines(NewsCategory.GENERAL) }
        }
        assertTrue(engine.requestHistory.isEmpty())
    }

    @Test
    fun `error statuses are explained`() {
        val expected = mapOf(
            400 to AppException.InvalidApiKey::class.java,
            401 to AppException.InvalidApiKey::class.java,
            403 to AppException.QuotaExceeded::class.java,
            429 to AppException.QuotaExceeded::class.java,
            500 to AppException.Server::class.java
        )
        expected.forEach { (status, type) ->
            val engine = MockEngine { respond("{}", HttpStatusCode.fromValue(status)) }
            assertThrows("status $status", type) {
                runBlocking { source(engine).getHeadlines(NewsCategory.GENERAL) }
            }
        }
    }
}
