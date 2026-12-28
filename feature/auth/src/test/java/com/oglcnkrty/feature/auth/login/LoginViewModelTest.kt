package com.oglcnkrty.feature.auth.login

import com.oglcnkrty.core.common.error.AppException
import com.oglcnkrty.core.domain.model.User
import com.oglcnkrty.core.domain.repository.UserRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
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
class LoginViewModelTest {

    private val repository = FakeUserRepository()
    private lateinit var viewModel: LoginViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        viewModel = LoginViewModel(repository)
    }

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `does nothing while a field is empty`() {
        viewModel.onUsernameChange("emilys")
        viewModel.login()

        assertFalse(viewModel.uiState.value.canSubmit)
        assertTrue(repository.logins.isEmpty())
    }

    @Test
    fun `sends one request even when tapped twice, then clears the form`() {
        fillForm()
        viewModel.login()
        viewModel.login()

        assertTrue(viewModel.uiState.value.isLoading)
        assertEquals(listOf("emilys" to "secret "), repository.logins)

        repository.result.complete(Unit)
        assertEquals(LoginUiState(), viewModel.uiState.value)
    }

    @Test
    fun `shows the error and keeps the form, until the user types again`() {
        fillForm()
        viewModel.login()
        repository.result.completeExceptionally(AppException.InvalidCredentials())

        val state = viewModel.uiState.value
        assertTrue(state.error is AppException.InvalidCredentials)
        assertEquals("secret ", state.password)
        assertTrue(state.canSubmit)

        viewModel.onPasswordChange("other")
        assertNull(viewModel.uiState.value.error)
    }

    private fun fillForm() {
        viewModel.onUsernameChange(" emilys ")
        viewModel.onPasswordChange("secret ")
    }

    private class FakeUserRepository : UserRepository {
        val logins = mutableListOf<Pair<String, String>>()
        val result = CompletableDeferred<Unit>()

        override val currentUser = flowOf<User?>(null)
        override suspend fun login(username: String, password: String) {
            logins += username to password
            result.await()
        }
        override suspend fun getUser(id: String): User = error("not used")
        override suspend fun refreshCurrentUser() = error("not used")
        override suspend fun logout() = error("not used")
    }
}
