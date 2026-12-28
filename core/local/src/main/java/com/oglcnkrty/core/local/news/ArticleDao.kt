package com.oglcnkrty.core.local.news

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface ArticleDao {

    @Query("SELECT * FROM articles WHERE category = :category ORDER BY position")
    fun observeByCategory(category: String): Flow<List<ArticleEntity>>

    @Query("SELECT MAX(fetchedAtMillis) FROM articles WHERE category = :category")
    suspend fun lastFetchedAt(category: String): Long?

    @Query("SELECT * FROM articles WHERE url = :url ORDER BY fetchedAtMillis DESC LIMIT 1")
    suspend fun findByUrl(url: String): ArticleEntity?

    @Query("DELETE FROM articles WHERE category = :category")
    suspend fun deleteByCategory(category: String)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(articles: List<ArticleEntity>)

    @Transaction
    suspend fun replaceCategory(category: String, articles: List<ArticleEntity>) {
        deleteByCategory(category)
        insertAll(articles)
    }
}
