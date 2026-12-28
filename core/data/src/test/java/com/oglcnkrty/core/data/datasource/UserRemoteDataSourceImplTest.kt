package com.oglcnkrty.core.data.datasource

import com.oglcnkrty.core.common.error.AppException
import com.oglcnkrty.core.domain.model.User
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import java.io.IOException
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import kotlinx.coroutines.runBlocking

class UserRemoteDataSourceImplTest {

    private val json = Json { ignoreUnknownKeys = true }
    private val emily = User("1", "Emily Johnson", "emilys", "emily@example.com", "https://img/1")
    private val emilyJson = """{"id":1,"username":"emilys","email":"emily@example.com",
        "firstName":"Emily","lastName":"Johnson","image":"https://img/1","accessToken":"ignored"}"""

    private fun source(engine: MockEngine) = UserRemoteDataSourceImpl(HttpClient(engine), json)

    @Test
    fun `login posts the credentials and returns the user`() = runTest {
        val engine = MockEngine { respond(emilyJson) }

        assertEquals(emily, source(engine).login("emilys", "secret"))

        val request = engine.requestHistory.single()
        assertEquals(HttpMethod.Post, request.method)
        assertEquals("/auth/login", request.url.encodedPath)
        assertEquals(
            """{"username":"emilys","password":"secret"}""",
            request.body.toByteArray().decodeToString()
        )
    }

    @Test
    fun `login reports wrong credentials`() {
        val engine = MockEngine { respond("{}", HttpStatusCode.BadRequest) }
        assertThrows(AppException.InvalidCredentials::class.java) {
            runBlocking { source(engine).login("emilys", "wrong") }
        }
    }

    @Test
    fun `getUser escapes the id in the path`() = runTest {
        val engine = MockEngine { respond(emilyJson) }

        assertEquals(emily, source(engine).getUser("1/2"))
        assertEquals("/users/1%2F2", engine.requestHistory.single().url.encodedPath)
    }

    @Test
    fun `network failure becomes NoConnection`() {
        val engine = MockEngine { throw IOException("offline") }
        assertThrows(AppException.NoConnection::class.java) {
            runBlocking { source(engine).getUser("1") }
        }
    }

    @Test
    fun `unreadable answer becomes Server`() {
        val engine = MockEngine { respond("<html>") }
        assertThrows(AppException.Server::class.java) {
            runBlocking { source(engine).getUser("1") }
        }
    }
}
