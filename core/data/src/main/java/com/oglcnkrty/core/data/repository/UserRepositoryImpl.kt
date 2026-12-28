package com.oglcnkrty.core.data.repository

import com.oglcnkrty.core.data.datasource.UserRemoteDataSource
import com.oglcnkrty.core.data.mapper.toStoredUser
import com.oglcnkrty.core.data.mapper.toUser
import com.oglcnkrty.core.domain.model.User
import com.oglcnkrty.core.domain.repository.UserRepository
import com.oglcnkrty.core.local.session.SessionStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class UserRepositoryImpl(
    private val userRemoteDataSource: UserRemoteDataSource,
    private val sessionStore: SessionStore
) : UserRepository {

    override val currentUser: Flow<User?> = sessionStore.user.map { it?.toUser() }

    override suspend fun login(username: String, password: String) {
        val user = userRemoteDataSource.login(username, password)
        sessionStore.save(user.toStoredUser())
    }

    override suspend fun getUser(id: String): User {
        return userRemoteDataSource.getUser(id)
    }

    override suspend fun refreshCurrentUser() {
        val userId = sessionStore.user.first()?.userId ?: return
        val user = getUser(userId)
        // The user may have signed out while the request was running.
        if (sessionStore.user.first()?.userId == userId) {
            sessionStore.save(user.toStoredUser())
        }
    }

    override suspend fun logout() {
        sessionStore.clear()
    }
}
