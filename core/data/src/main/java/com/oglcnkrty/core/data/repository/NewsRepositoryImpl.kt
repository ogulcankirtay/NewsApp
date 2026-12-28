package com.oglcnkrty.core.data.repository

import com.oglcnkrty.core.data.datasource.NewsRemoteDataSource
import com.oglcnkrty.core.data.mapper.toArticle
import com.oglcnkrty.core.data.mapper.toEntity
import com.oglcnkrty.core.domain.model.Article
import com.oglcnkrty.core.domain.model.NewsCategory
import com.oglcnkrty.core.domain.repository.NewsRepository
import com.oglcnkrty.core.local.news.ArticleDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class NewsRepositoryImpl(
    private val newsRemoteDataSource: NewsRemoteDataSource,
    private val articleDao: ArticleDao,
    private val now: () -> Long = System::currentTimeMillis
) : NewsRepository {

    override fun observeHeadlines(category: NewsCategory): Flow<List<Article>> =
        articleDao.observeByCategory(category.name).map { entities -> entities.map { it.toArticle() } }

    override suspend fun refreshHeadlines(category: NewsCategory, force: Boolean) {
        val lastFetchedAt = articleDao.lastFetchedAt(category.name)
        if (!force && lastFetchedAt != null && now() - lastFetchedAt in 0 until MAX_AGE_MILLIS) return

        val articles = newsRemoteDataSource.getHeadlines(category)
        val fetchedAt = now()
        articleDao.replaceCategory(
            category.name,
            articles.mapIndexed { index, article -> article.toEntity(category, index, fetchedAt) }
        )
    }

    override suspend fun getArticle(url: String): Article? = articleDao.findByUrl(url)?.toArticle()

    private companion object {
        // The free GNews plan allows 100 requests a day, so switching tabs must not always hit it.
        const val MAX_AGE_MILLIS = 15 * 60 * 1000L
    }
}
