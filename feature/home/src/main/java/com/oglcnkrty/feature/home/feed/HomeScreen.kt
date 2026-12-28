package com.oglcnkrty.feature.home.feed

import android.text.format.DateUtils
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.oglcnkrty.core.common.ui.LoadingView
import com.oglcnkrty.core.common.ui.MessageView
import com.oglcnkrty.core.common.ui.messageRes
import com.oglcnkrty.core.domain.model.Article
import com.oglcnkrty.core.domain.model.NewsCategory
import com.oglcnkrty.feature.home.R
import org.koin.androidx.compose.koinViewModel

@Composable
fun HomeScreen(
    onArticleClick: (Article) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    Column(modifier = modifier.fillMaxSize()) {
        CategoryRow(selected = uiState.category, onSelect = viewModel::onCategorySelected)
        HeadlinesContent(uiState, onArticleClick, onRefresh = viewModel::refresh)
    }
}

@Composable
private fun CategoryRow(selected: NewsCategory, onSelect: (NewsCategory) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(NewsCategory.entries) { category ->
            FilterChip(
                selected = category == selected,
                onClick = { onSelect(category) },
                label = { Text(stringResource(category.labelRes())) }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HeadlinesContent(
    uiState: HomeUiState,
    onArticleClick: (Article) -> Unit,
    onRefresh: () -> Unit
) {
    val error = uiState.error
    if (uiState.articles.isEmpty() && uiState.isLoading) {
        LoadingView()
        return
    }
    PullToRefreshBox(
        isRefreshing = uiState.isLoading,
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize()
    ) {
        when {
            uiState.articles.isNotEmpty() -> ArticleList(uiState.articles, error?.messageRes(), onArticleClick)
            error != null -> MessageView(stringResource(error.messageRes()), onRetry = onRefresh)
            else -> MessageView(stringResource(R.string.home_empty), onRetry = onRefresh)
        }
    }
}

@Composable
private fun ArticleList(
    articles: List<Article>,
    errorRes: Int?,
    onArticleClick: (Article) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        if (errorRes != null) {
            // Outside the list, which would otherwise keep its position and leave this off-screen.
            Text(
                text = stringResource(R.string.home_showing_saved, stringResource(errorRes)),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(start = 16.dp, top = 8.dp, end = 16.dp)
            )
        }
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(articles, key = { it.url }) { article ->
                ArticleCard(article, onClick = { onArticleClick(article) })
            }
        }
    }
}

@Composable
private fun ArticleCard(article: Article, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        if (article.imageUrl != null) {
            AsyncImage(
                model = article.imageUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            )
        }
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = article.title, style = MaterialTheme.typography.titleMedium)
            if (article.description.isNotEmpty()) {
                Text(
                    text = article.description,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
            ArticleMeta(article)
        }
    }
}

/** Source name and how long ago the article was published. */
@Composable
internal fun ArticleMeta(article: Article) {
    val time = article.publishedAtMillis.takeIf { it > 0 }
        ?.let { DateUtils.getRelativeTimeSpanString(it).toString() }
    Text(
        text = listOfNotNull(article.sourceName.ifEmpty { null }, time).joinToString(" · "),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

private fun NewsCategory.labelRes(): Int = when (this) {
    NewsCategory.GENERAL -> R.string.category_general
    NewsCategory.WORLD -> R.string.category_world
    NewsCategory.NATION -> R.string.category_nation
    NewsCategory.BUSINESS -> R.string.category_business
    NewsCategory.TECHNOLOGY -> R.string.category_technology
    NewsCategory.ENTERTAINMENT -> R.string.category_entertainment
    NewsCategory.SPORTS -> R.string.category_sports
    NewsCategory.SCIENCE -> R.string.category_science
    NewsCategory.HEALTH -> R.string.category_health
}
