package com.oglcnkrty.core.domain.repository

import com.oglcnkrty.core.domain.model.Article
import com.oglcnkrty.core.domain.model.NewsCategory
import kotlinx.coroutines.flow.Flow

/** Suspending functions throw [com.oglcnkrty.core.common.error.AppException] on expected failures. */
interface NewsRepository {

    /** Headlines stored on the device, in the order the server returned them. */
    fun observeHeadlines(category: NewsCategory): Flow<List<Article>>

    /** Downloads headlines when the stored ones are old, or always when [force] is true. */
    suspend fun refreshHeadlines(category: NewsCategory, force: Boolean = false)

    suspend fun getArticle(url: String): Article?
}
