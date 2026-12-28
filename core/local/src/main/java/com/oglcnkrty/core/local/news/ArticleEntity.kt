package com.oglcnkrty.core.local.news

import androidx.room.Entity

/** An article can be in several categories, so each category keeps its own copy. */
@Entity(tableName = "articles", primaryKeys = ["category", "url"])
data class ArticleEntity(
    val category: String,
    val url: String,
    val position: Int,
    val title: String,
    val description: String,
    val content: String,
    val imageUrl: String?,
    val sourceName: String,
    val publishedAtMillis: Long,
    val fetchedAtMillis: Long
)
