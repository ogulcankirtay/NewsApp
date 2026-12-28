package com.oglcnkrty.feature.home.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.oglcnkrty.core.common.error.AppException
import com.oglcnkrty.core.domain.model.Article
import com.oglcnkrty.core.domain.model.NewsCategory
import com.oglcnkrty.core.domain.repository.NewsRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val category: NewsCategory = NewsCategory.GENERAL,
    val articles: List<Article> = emptyList(),
    val isLoading: Boolean = true,
    val error: AppException? = null
)

class HomeViewModel(
    private val newsRepository: NewsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private var observeJob: Job? = null
    private var refreshJob: Job? = null

    init {
        load(NewsCategory.GENERAL)
    }

    fun onCategorySelected(category: NewsCategory) {
        if (category != _uiState.value.category) load(category)
    }

    fun refresh() = refresh(force = true)

    private fun load(category: NewsCategory) {
        observeJob?.cancel()
        _uiState.value = HomeUiState(category = category)
        observeJob = viewModelScope.launch {
            newsRepository.observeHeadlines(category).collect { articles ->
                _uiState.update { it.copy(articles = articles) }
            }
        }
        refresh(force = false)
    }

    private fun refresh(force: Boolean) {
        refreshJob?.cancel()
        _uiState.update { it.copy(isLoading = true, error = null) }
        refreshJob = viewModelScope.launch {
            try {
                newsRepository.refreshHeadlines(_uiState.value.category, force)
                _uiState.update { it.copy(isLoading = false) }
            } catch (e: AppException) {
                _uiState.update { it.copy(isLoading = false, error = e) }
            }
        }
    }
}
