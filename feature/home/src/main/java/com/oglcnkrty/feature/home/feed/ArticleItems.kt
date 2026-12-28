package com.oglcnkrty.feature.home.feed

import android.text.format.DateUtils
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.oglcnkrty.core.domain.model.Article

/** Keeps text lines readable on tablets and in landscape. */
internal fun Modifier.readableWidth() = widthIn(max = 640.dp).fillMaxWidth()

/**
 * The first story is larger than the rest, so the list has a clear starting point. On wide screens
 * the picture moves next to the text, where a full-width one would fill the whole window.
 */
@Composable
internal fun LeadArticle(article: Article, onClick: () -> Unit) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        if (maxWidth >= 520.dp) {
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                LeadImage(article, Modifier.weight(1f))
                LeadText(article, Modifier.weight(1f))
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LeadImage(article, Modifier.fillMaxWidth())
                LeadText(article, Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun LeadImage(article: Article, modifier: Modifier) {
    ArticleImage(url = article.imageUrl, modifier = modifier.aspectRatio(16f / 9f))
}

@Composable
private fun LeadText(article: Article, modifier: Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = article.title,
            style = MaterialTheme.typography.headlineSmall,
            maxLines = 4,
            overflow = TextOverflow.Ellipsis
        )
        if (article.description.isNotEmpty()) {
            Text(
                text = article.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        ArticleMeta(article)
    }
}

@Composable
internal fun ArticleRow(article: Article, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = article.title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            ArticleMeta(article)
        }
        if (article.imageUrl != null) {
            ArticleImage(url = article.imageUrl, modifier = Modifier.size(96.dp))
        }
    }
}

/** Source name and how long ago the article was published. */
@Composable
internal fun ArticleMeta(article: Article) {
    val time = article.publishedAtMillis.takeIf { it > 0 }
        ?.let { DateUtils.getRelativeTimeSpanString(it).toString() }
    Text(
        text = buildAnnotatedString {
            withStyle(
                SpanStyle(color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
            ) { append(article.sourceName) }
            if (time != null) {
                if (article.sourceName.isNotEmpty()) append(" · ")
                append(time)
            }
        },
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}
