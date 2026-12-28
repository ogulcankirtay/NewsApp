package com.oglcnkrty.feature.home.feed

import android.text.format.DateFormat
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.oglcnkrty.core.common.error.AppException
import com.oglcnkrty.core.common.ui.MessageView
import com.oglcnkrty.core.common.ui.iconRes
import com.oglcnkrty.core.common.ui.messageRes
import com.oglcnkrty.core.domain.model.Article
import com.oglcnkrty.core.domain.model.NewsCategory
import com.oglcnkrty.feature.home.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import org.koin.androidx.compose.koinViewModel
import com.oglcnkrty.core.common.R as CommonR

@Composable
fun HomeScreen(
    onArticleClick: (Article) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
    viewModel: HomeViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    Column(modifier = modifier.fillMaxSize()) {
        HomeTopBar()
        CategoryTabs(selected = uiState.category, onSelect = viewModel::onCategorySelected)
        // A new category starts at the top of its own list.
        key(uiState.category) {
            HeadlinesContent(uiState, contentPadding, onArticleClick, onRefresh = viewModel::refresh)
        }
    }
}

/** Not a TopAppBar: its fixed height cuts off two lines of text at large font sizes. */
@Composable
private fun HomeTopBar() {
    val locale = Locale.getDefault()
    val today = SimpleDateFormat(DateFormat.getBestDateTimePattern(locale, "EEEEdMMMM"), locale)
        .format(Date())
    Column(
        modifier = Modifier
            .statusBarsPadding()
            .padding(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 4.dp)
    ) {
        Text(
            text = stringResource(R.string.home_title),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.semantics { heading() }
        )
        Text(
            text = today,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CategoryTabs(selected: NewsCategory, onSelect: (NewsCategory) -> Unit) {
    PrimaryScrollableTabRow(selectedTabIndex = selected.ordinal, edgePadding = 4.dp, minTabWidth = 72.dp) {
        NewsCategory.entries.forEach { category ->
            Tab(
                selected = category == selected,
                onClick = { onSelect(category) },
                text = { Text(stringResource(category.labelRes())) },
                unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HeadlinesContent(
    uiState: HomeUiState,
    contentPadding: PaddingValues,
    onArticleClick: (Article) -> Unit,
    onRefresh: () -> Unit
) {
    val error = uiState.error
    if (uiState.articles.isEmpty() && uiState.isLoading) {
        HeadlinesSkeleton()
        return
    }
    PullToRefreshBox(
        isRefreshing = uiState.isLoading,
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize()
    ) {
        when {
            uiState.articles.isNotEmpty() ->
                ArticleList(uiState.articles, error, contentPadding, onArticleClick)
            error != null -> MessageView(
                message = stringResource(error.messageRes()),
                icon = error.iconRes(),
                onRetry = onRefresh
            )
            else -> MessageView(
                message = stringResource(R.string.home_empty),
                icon = CommonR.drawable.ic_news,
                onRetry = onRefresh
            )
        }
    }
}

@Composable
private fun ArticleList(
    articles: List<Article>,
    error: AppException?,
    contentPadding: PaddingValues,
    onArticleClick: (Article) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        // Outside the list, which would otherwise keep its position and leave this off-screen.
        if (error != null) SavedNewsBanner(error)
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = contentPadding,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            itemsIndexed(articles, key = { _, article -> article.url }) { index, article ->
                Column(modifier = Modifier.readableWidth()) {
                    if (index == 0) {
                        LeadArticle(article, onClick = { onArticleClick(article) })
                    } else {
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant
                        )
                        ArticleRow(article, onClick = { onArticleClick(article) })
                    }
                }
            }
        }
    }
}

@Composable
private fun SavedNewsBanner(error: AppException) {
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .readableWidth()
            .padding(start = 16.dp, top = 12.dp, end = 16.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(error.iconRes()),
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = stringResource(R.string.home_showing_saved, stringResource(error.messageRes())),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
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
