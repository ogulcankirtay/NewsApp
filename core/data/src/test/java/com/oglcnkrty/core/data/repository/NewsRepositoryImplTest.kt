package com.oglcnkrty.core.data.repository

import com.oglcnkrty.core.common.error.AppException
import com.oglcnkrty.core.data.datasource.NewsRemoteDataSource
import com.oglcnkrty.core.domain.model.Article
import com.oglcnkrty.core.domain.model.NewsCategory
import com.oglcnkrty.core.local.news.ArticleDao
import com.oglcnkrty.core.local.news.ArticleEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class NewsRepositoryImplTest {

    private var now = 1_000_000L
    private val remote = FakeRemote()
    private val repository = NewsRepositoryImpl(remote, FakeDao(), now = { now })

    private fun article(id: Int) = Article("https://news/$id", "Title $id", "", "", null, "Source", 0)

    @Test
    fun `downloaded headlines keep the server order and can be opened`() = runTest {
        remote.articles = listOf(article(2), article(1))

        repository.refreshHeadlines(NewsCategory.GENERAL)

        assertEquals(
            listOf(article(2), article(1)),
            repository.observeHeadlines(NewsCategory.GENERAL).first()
        )
        assertEquals(article(1), repository.getArticle("https://news/1"))
        assertNull(repository.getArticle("https://news/9"))
    }

    @Test
    fun `recent headlines are not downloaded again unless forced`() = runTest {
        remote.articles = listOf(article(1))
        repository.refreshHeadlines(NewsCategory.GENERAL)

        now += 14 * 60 * 1000
        repository.refreshHeadlines(NewsCategory.GENERAL)
        assertEquals(1, remote.calls)

        repository.refreshHeadlines(NewsCategory.GENERAL, force = true)
        assertEquals(2, remote.calls)

        now += 15 * 60 * 1000
        repository.refreshHeadlines(NewsCategory.GENERAL)
        assertEquals(3, remote.calls)
    }

    @Test
    fun `categories are stored separately`() = runTest {
        remote.articles = listOf(article(1))
        repository.refreshHeadlines(NewsCategory.GENERAL)
        remote.articles = listOf(article(2))
        repository.refreshHeadlines(NewsCategory.SPORTS)

        assertEquals(listOf(article(1)), repository.observeHeadlines(NewsCategory.GENERAL).first())
        assertEquals(listOf(article(2)), repository.observeHeadlines(NewsCategory.SPORTS).first())
    }

    @Test
    fun `failed refresh keeps the saved headlines`() = runTest {
        remote.articles = listOf(article(1))
        repository.refreshHeadlines(NewsCategory.GENERAL)
        remote.error = AppException.NoConnection()

        assertThrows(AppException.NoConnection::class.java) {
            runBlocking { repository.refreshHeadlines(NewsCategory.GENERAL, force = true) }
        }
        assertEquals(listOf(article(1)), repository.observeHeadlines(NewsCategory.GENERAL).first())
    }

    private class FakeRemote : NewsRemoteDataSource {
        var articles = emptyList<Article>()
        var error: AppException? = null
        var calls = 0

        override suspend fun getHeadlines(category: NewsCategory): List<Article> {
            calls++
            error?.let { throw it }
            return articles
        }
    }

    private class FakeDao : ArticleDao {
        private val rows = MutableStateFlow(emptyList<ArticleEntity>())

        override fun observeByCategory(category: String) =
            rows.map { all -> all.filter { it.category == category }.sortedBy { it.position } }

        override suspend fun lastFetchedAt(category: String) =
            rows.value.filter { it.category == category }.maxOfOrNull { it.fetchedAtMillis }

        override suspend fun findByUrl(url: String) = rows.value.find { it.url == url }

        override suspend fun deleteByCategory(category: String) {
            rows.value = rows.value.filterNot { it.category == category }
        }

        override suspend fun insertAll(articles: List<ArticleEntity>) {
            rows.value += articles
        }
    }
}
