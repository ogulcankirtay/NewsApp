package com.oglcnkrty.core.data.datasource

import com.oglcnkrty.core.domain.model.Article
import com.oglcnkrty.core.domain.model.NewsCategory

interface NewsRemoteDataSource {
    suspend fun getHeadlines(category: NewsCategory): List<Article>
}
