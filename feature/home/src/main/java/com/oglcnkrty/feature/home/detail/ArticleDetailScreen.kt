package com.oglcnkrty.feature.home.detail

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.oglcnkrty.core.common.ui.LoadingView
import com.oglcnkrty.core.domain.model.Article
import com.oglcnkrty.feature.home.R
import com.oglcnkrty.feature.home.feed.ArticleMeta
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun ArticleDetailScreen(
    articleUrl: String,
    modifier: Modifier = Modifier,
    viewModel: ArticleDetailViewModel = koinViewModel { parametersOf(articleUrl) }
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    when (val state = uiState) {
        ArticleDetailUiState.Loading -> LoadingView(modifier)
        ArticleDetailUiState.NotFound -> Text(
            text = stringResource(R.string.detail_not_found),
            modifier = modifier.padding(16.dp)
        )
        is ArticleDetailUiState.Loaded -> ArticleDetail(state.article, modifier)
    }
}

@Composable
private fun ArticleDetail(article: Article, modifier: Modifier) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val noBrowser = stringResource(R.string.detail_no_browser)
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(text = article.title, style = MaterialTheme.typography.headlineSmall)
        ArticleMeta(article)
        if (article.imageUrl != null) {
            AsyncImage(
                model = article.imageUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
            )
        }
        Text(
            text = article.content.ifEmpty { article.description },
            style = MaterialTheme.typography.bodyLarge
        )
        Button(
            onClick = {
                try {
                    uriHandler.openUri(article.url)
                } catch (_: IllegalArgumentException) {
                    Toast.makeText(context, noBrowser, Toast.LENGTH_SHORT).show()
                }
            }
        ) {
            Text(stringResource(R.string.detail_read_full))
        }
    }
}
