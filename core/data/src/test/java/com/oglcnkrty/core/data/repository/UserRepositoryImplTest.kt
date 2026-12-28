package com.oglcnkrty.core.data.repository

import com.oglcnkrty.core.common.error.AppException
import com.oglcnkrty.core.data.datasource.UserRemoteDataSource
import com.oglcnkrty.core.domain.model.User
import com.oglcnkrty.core.local.session.SessionStore
import com.oglcnkrty.core.local.session.StoredUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class UserRepositoryImplTest {

    private val user = User("1", "Emily Johnson", "emilys", "emily@example.com", null)
    private val remote = FakeRemote()
    private val session = FakeSession()
    private val repository = UserRepositoryImpl(remote, session)

    @Test
    fun `login keeps the user signed in until logout`() = runTest {
        assertNull(repository.currentUser.first())

        repository.login("emilys", "secret")
        assertEquals(user, repository.currentUser.first())

        repository.logout()
        assertNull(repository.currentUser.first())
    }

    @Test
    fun `failed login stores nothing`() {
        remote.loginError = AppException.InvalidCredentials()
        assertThrows(AppException.InvalidCredentials::class.java) {
            runBlocking { repository.login("emilys", "wrong") }
        }
        assertNull(session.user.value)
    }

    @Test
    fun `refresh stores the new data`() = runTest {
        repository.login("emilys", "secret")
        remote.user = user.copy(name = "Emily Smith")

        repository.refreshCurrentUser()

        assertEquals("Emily Smith", repository.currentUser.first()?.name)
    }

    @Test
    fun `refresh does not sign the user back in after a logout`() = runTest {
        repository.login("emilys", "secret")
        remote.onGetUser = { repository.logout() }

        repository.refreshCurrentUser()

        assertNull(repository.currentUser.first())
    }

    private inner class FakeRemote : UserRemoteDataSource {
        var user = this@UserRepositoryImplTest.user
        var loginError: AppException? = null
        var onGetUser: suspend () -> Unit = {}

        override suspend fun login(username: String, password: String): User {
            loginError?.let { throw it }
            return user
        }

        override suspend fun getUser(id: String): User {
            onGetUser()
            return user
        }
    }

    private class FakeSession : SessionStore {
        override val user = MutableStateFlow<StoredUser?>(null)
        override suspend fun save(user: StoredUser) { this.user.value = user }
        override suspend fun clear() { user.value = null }
    }
}
