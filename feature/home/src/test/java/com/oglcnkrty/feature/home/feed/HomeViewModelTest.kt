package com.oglcnkrty.feature.home.feed

import com.oglcnkrty.core.common.error.AppException
import com.oglcnkrty.core.domain.model.Article
import com.oglcnkrty.core.domain.model.NewsCategory
import com.oglcnkrty.core.domain.repository.NewsRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private val repository = FakeNewsRepository()

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `loads general news first`() {
        val viewModel = HomeViewModel(repository)
        assertTrue(viewModel.uiState.value.isLoading)

        repository.finish(NewsCategory.GENERAL, listOf(article("a")))

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals(listOf(article("a")), state.articles)
        assertEquals(listOf(NewsCategory.GENERAL to false), repository.refreshes)
    }

    @Test
    fun `switching category drops the old news and the old request`() {
        val viewModel = HomeViewModel(repository)
        val generalRequest = repository.pending

        viewModel.onCategorySelected(NewsCategory.SPORTS)
        generalRequest.completeExceptionally(AppException.Server())
        repository.saved.value += NewsCategory.GENERAL to listOf(article("a"))

        val state = viewModel.uiState.value
        assertEquals(NewsCategory.SPORTS, state.category)
        assertTrue(state.isLoading)
        assertTrue(state.articles.isEmpty())
        assertNull(state.error)
    }

    @Test
    fun `failed refresh keeps the saved news next to the error`() {
        val viewModel = HomeViewModel(repository)
        repository.finish(NewsCategory.GENERAL, listOf(article("a")))

        viewModel.refresh()
        repository.pending.completeExceptionally(AppException.NoConnection())

        val state = viewModel.uiState.value
        assertTrue(state.error is AppException.NoConnection)
        assertEquals(listOf(article("a")), state.articles)
        assertEquals(NewsCategory.GENERAL to true, repository.refreshes.last())
    }

    private fun article(url: String) = Article(url, "Title", "", "", null, "Source", 0)

    private class FakeNewsRepository : NewsRepository {
        val saved = MutableStateFlow(emptyMap<NewsCategory, List<Article>>())
        val refreshes = mutableListOf<Pair<NewsCategory, Boolean>>()
        var pending = CompletableDeferred<Unit>()

        fun finish(category: NewsCategory, articles: List<Article>) {
            saved.value += category to articles
            pending.complete(Unit)
        }

        override fun observeHeadlines(category: NewsCategory) = saved.map { it[category].orEmpty() }

        override suspend fun refreshHeadlines(category: NewsCategory, force: Boolean) {
            refreshes += category to force
            pending = CompletableDeferred()
            pending.await()
        }

        override suspend fun getArticle(url: String): Article? = error("not used")
    }
}
