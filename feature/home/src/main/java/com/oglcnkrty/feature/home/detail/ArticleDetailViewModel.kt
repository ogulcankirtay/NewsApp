package com.oglcnkrty.feature.home.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.oglcnkrty.core.domain.model.Article
import com.oglcnkrty.core.domain.repository.NewsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface ArticleDetailUiState {
    data object Loading : ArticleDetailUiState
    data object NotFound : ArticleDetailUiState
    data class Loaded(val article: Article) : ArticleDetailUiState
}

class ArticleDetailViewModel(
    private val articleUrl: String,
    private val newsRepository: NewsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<ArticleDetailUiState>(ArticleDetailUiState.Loading)
    val uiState: StateFlow<ArticleDetailUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val article = newsRepository.getArticle(articleUrl)
            _uiState.value =
                if (article == null) ArticleDetailUiState.NotFound
                else ArticleDetailUiState.Loaded(article)
        }
    }
}
