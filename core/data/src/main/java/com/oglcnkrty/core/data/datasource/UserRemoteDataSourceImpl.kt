package com.oglcnkrty.core.data.datasource

import com.oglcnkrty.core.common.error.AppException
import com.oglcnkrty.core.data.mapper.toUser
import com.oglcnkrty.core.data.model.LoginRequest
import com.oglcnkrty.core.data.model.UserDto
import com.oglcnkrty.core.domain.model.User
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.appendPathSegments
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.serialization.json.Json

/** Uses DummyJSON (https://dummyjson.com), a public service with fake users. */
class UserRemoteDataSourceImpl(
    private val restApi: HttpClient,
    private val json: Json
) : UserRemoteDataSource {

    override suspend fun login(username: String, password: String): User = remoteCall {
        val response = restApi.post("$BASE_URL/auth/login") {
            contentType(ContentType.Application.Json)
            setBody(json.encodeToString(LoginRequest(username, password)))
        }
        if (response.status == HttpStatusCode.BadRequest ||
            response.status == HttpStatusCode.Unauthorized
        ) {
            throw AppException.InvalidCredentials()
        }
        response.toUser()
    }

    override suspend fun getUser(id: String): User = remoteCall {
        restApi.get(BASE_URL) {
            url { appendPathSegments(listOf("users", id), encodeSlash = true) }
        }.toUser()
    }

    private suspend fun HttpResponse.toUser(): User {
        if (!status.isSuccess()) throw AppException.Server()
        return json.decodeFromString<UserDto>(bodyAsText()).toUser()
    }

    private companion object {
        const val BASE_URL = "https://dummyjson.com"
    }
}
