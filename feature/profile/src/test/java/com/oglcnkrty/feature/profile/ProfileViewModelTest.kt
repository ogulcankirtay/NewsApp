package com.oglcnkrty.feature.profile

import com.oglcnkrty.core.common.error.AppException
import com.oglcnkrty.core.domain.model.User
import com.oglcnkrty.core.domain.repository.UserRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileViewModelTest {

    private val user = User("1", "Emily Johnson", "emilys", "emily@example.com", null)
    private val repository = FakeUserRepository()

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `shows the saved user and refreshes it`() {
        repository.onRefresh = { repository.currentUser.value = user.copy(name = "Emily Smith") }
        val viewModel = ProfileViewModel(repository)

        assertEquals(ProfileUiState(user = user.copy(name = "Emily Smith")), viewModel.uiState.value)
    }

    @Test
    fun `still shows the saved user when the refresh fails`() {
        repository.onRefresh = { throw AppException.NoConnection() }
        val viewModel = ProfileViewModel(repository)

        assertEquals(user, viewModel.uiState.value.user)
        assertTrue(viewModel.uiState.value.error is AppException.NoConnection)
    }

    @Test
    fun `logout signs the user out`() {
        ProfileViewModel(repository).logout()
        assertNull(repository.currentUser.value)
    }

    private inner class FakeUserRepository : UserRepository {
        var onRefresh: () -> Unit = {}

        override val currentUser = MutableStateFlow<User?>(user)
        override suspend fun login(username: String, password: String) = error("not used")
        override suspend fun getUser(id: String): User = error("not used")
        override suspend fun refreshCurrentUser() = onRefresh()
        override suspend fun logout() { currentUser.value = null }
    }
}
