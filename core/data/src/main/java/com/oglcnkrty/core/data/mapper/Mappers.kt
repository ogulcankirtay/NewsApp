package com.oglcnkrty.core.data.mapper

import com.oglcnkrty.core.data.model.ArticleDto
import com.oglcnkrty.core.data.model.UserDto
import com.oglcnkrty.core.domain.model.Article
import com.oglcnkrty.core.domain.model.NewsCategory
import com.oglcnkrty.core.domain.model.User
import com.oglcnkrty.core.local.news.ArticleEntity
import com.oglcnkrty.core.local.session.StoredUser
import kotlin.time.Instant

// GNews ends shortened content with a note such as "... [1234 chars]".
private val TRUNCATION_MARK = Regex("""\s*\[\d+ chars]$""")

fun UserDto.toUser() = User(
    userId = id.toString(),
    name = "$firstName $lastName".trim().ifEmpty { username },
    username = username,
    email = email,
    imageUrl = image
)

fun User.toStoredUser() = StoredUser(userId, name, username, email, imageUrl)

fun StoredUser.toUser() = User(userId, name, username, email, imageUrl)

fun ArticleDto.toArticle() = Article(
    url = url,
    title = title,
    description = description.orEmpty(),
    content = content.orEmpty().replace(TRUNCATION_MARK, ""),
    imageUrl = image,
    sourceName = source.name,
    publishedAtMillis = Instant.parseOrNull(publishedAt)?.toEpochMilliseconds() ?: 0L
)

fun Article.toEntity(category: NewsCategory, position: Int, fetchedAtMillis: Long) = ArticleEntity(
    category = category.name,
    url = url,
    position = position,
    title = title,
    description = description,
    content = content,
    imageUrl = imageUrl,
    sourceName = sourceName,
    publishedAtMillis = publishedAtMillis,
    fetchedAtMillis = fetchedAtMillis
)

fun ArticleEntity.toArticle() = Article(
    url = url,
    title = title,
    description = description,
    content = content,
    imageUrl = imageUrl,
    sourceName = sourceName,
    publishedAtMillis = publishedAtMillis
)
