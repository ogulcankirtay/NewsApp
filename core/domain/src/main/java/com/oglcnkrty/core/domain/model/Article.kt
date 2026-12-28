package com.oglcnkrty.core.domain.model

data class Article(
    val url: String,
    val title: String,
    val description: String,
    val content: String,
    val imageUrl: String?,
    val sourceName: String,
    val publishedAtMillis: Long
)
