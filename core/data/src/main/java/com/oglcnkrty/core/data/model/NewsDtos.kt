package com.oglcnkrty.core.data.model

import kotlinx.serialization.Serializable

@Serializable
data class HeadlinesResponse(val articles: List<ArticleDto> = emptyList())

@Serializable
data class ArticleDto(
    val title: String,
    val description: String? = null,
    val content: String? = null,
    val url: String,
    val image: String? = null,
    val publishedAt: String,
    val source: SourceDto
)

@Serializable
data class SourceDto(val name: String = "")
