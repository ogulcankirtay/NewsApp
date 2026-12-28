package com.oglcnkrty.core.domain.repository

import com.oglcnkrty.core.domain.model.User
import kotlinx.coroutines.flow.Flow

/** Suspending functions throw [com.oglcnkrty.core.common.error.AppException] on expected failures. */
interface UserRepository {

    /** The signed-in user, or null when nobody is signed in. Survives app restarts. */
    val currentUser: Flow<User?>

    suspend fun login(username: String, password: String)

    suspend fun getUser(id: String): User

    /** Reloads the signed-in user from the server. */
    suspend fun refreshCurrentUser()

    suspend fun logout()
}
