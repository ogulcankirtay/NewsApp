package com.oglcnkrty.feature.home.detail

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.oglcnkrty.core.common.ui.LoadingView
import com.oglcnkrty.core.domain.model.Article
import com.oglcnkrty.feature.home.R
import com.oglcnkrty.feature.home.feed.ArticleImage
import com.oglcnkrty.feature.home.feed.ArticleMeta
import com.oglcnkrty.feature.home.feed.readableWidth
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArticleDetailScreen(
    articleUrl: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ArticleDetailViewModel = koinViewModel { parametersOf(articleUrl) }
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val article = (uiState as? ArticleDetailUiState.Loaded)?.article
    val context = LocalContext.current
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.detail_back)
                        )
                    }
                },
                actions = {
                    if (article != null) {
                        IconButton(onClick = { context.share(article) }) {
                            Icon(
                                painter = painterResource(R.drawable.ic_share),
                                contentDescription = stringResource(R.string.detail_share)
                            )
                        }
                    }
                },
                scrollBehavior = scrollBehavior
            )
        },
        bottomBar = { if (article != null) ReadFullBar(article.url) }
    ) { padding ->
        when (uiState) {
            ArticleDetailUiState.Loading -> LoadingView(Modifier.padding(padding))
            ArticleDetailUiState.NotFound -> Text(
                text = stringResource(R.string.detail_not_found),
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier
                    .padding(padding)
                    .padding(16.dp)
            )
            is ArticleDetailUiState.Loaded ->
                if (article != null) ArticleBody(article, Modifier.padding(padding))
        }
    }
}

@Composable
private fun ArticleBody(article: Article, modifier: Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .readableWidth()
                .padding(start = 20.dp, end = 20.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ArticleMeta(article)
            Text(
                text = article.title,
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.semantics { heading() }
            )
            if (article.imageUrl != null) {
                ArticleImage(
                    url = article.imageUrl,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                )
            }
            Text(
                text = article.content.ifEmpty { article.description },
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}

/** The API only sends the start of the text, so the way to the rest is always in reach. */
@Composable
private fun ReadFullBar(url: String) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val noBrowser = stringResource(R.string.detail_no_browser)
    Surface(color = MaterialTheme.colorScheme.surfaceContainer) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Button(
                onClick = {
                    try {
                        uriHandler.openUri(url)
                    } catch (_: IllegalArgumentException) {
                        Toast.makeText(context, noBrowser, Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.readableWidth()
            ) {
                Text(stringResource(R.string.detail_read_full))
            }
        }
    }
}

private fun Context.share(article: Article) {
    val send = Intent(Intent.ACTION_SEND)
        .setType("text/plain")
        .putExtra(Intent.EXTRA_SUBJECT, article.title)
        .putExtra(Intent.EXTRA_TEXT, "${article.title}\n${article.url}")
    startActivity(Intent.createChooser(send, null))
}
