package api

import io.qameta.allure.Description
import io.qameta.allure.Epic
import io.qameta.allure.Feature
import io.qameta.allure.Story
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

@Epic("API testing")
@Feature("JSONPlaceholder API")
class JsonPlaceholderApiTest {

    private fun createClient(
        statusCode: HttpStatusCode,
        responseBody: String
    ): HttpClient {
        val mockEngine = MockEngine {
            respond(
                content = responseBody,
                status = statusCode,
                headers = headersOf(HttpHeaders.ContentType, "application/json")
            )
        }

        return HttpClient(mockEngine) {
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                })
            }
        }
    }

    @Test
    @Story("Get post")
    @Description("Проверка успешного получения поста по корректному id")
    fun `getPost returns post when data is correct`() = runTest {
        val client = createClient(
            HttpStatusCode.OK,
            """
            {
              "userId": 1,
              "id": 1,
              "title": "Test title",
              "body": "Test body"
            }
            """.trimIndent()
        )

        val api = JsonPlaceholderApi(client)

        val result = api.getPost(1)

        assertEquals(1, result.userId)
        assertEquals(1, result.id)
        assertEquals("Test title", result.title)
        assertEquals("Test body", result.body)
    }

    @Test
    @Story("Get post")
    @Description("Проверка ошибки при получении поста, если сервер вернул 404")
    fun `getPost throws exception when server returns error`() = runTest {
        val client = createClient(
            HttpStatusCode.NotFound,
            """{"error": "Post not found"}"""
        )

        val api = JsonPlaceholderApi(client)

        val exception = assertFailsWith<IllegalStateException> {
            api.getPost(999)
        }

        assertEquals("Failed to load post", exception.message)
    }

    @Test
    @Story("Get user")
    @Description("Проверка успешного получения пользователя по корректному id")
    fun `getUser returns user when data is correct`() = runTest {
        val client = createClient(
            HttpStatusCode.OK,
            """
            {
              "id": 1,
              "name": "Leanne Graham",
              "username": "Bret",
              "email": "leanne@example.com"
            }
            """.trimIndent()
        )

        val api = JsonPlaceholderApi(client)

        val result = api.getUser(1)

        assertEquals(1, result.id)
        assertEquals("Leanne Graham", result.name)
        assertEquals("Bret", result.username)
        assertEquals("leanne@example.com", result.email)
    }

    @Test
    @Story("Get user")
    @Description("Проверка ошибки при получении пользователя, если сервер вернул 500")
    fun `getUser throws exception when server returns error`() = runTest {
        val client = createClient(
            HttpStatusCode.InternalServerError,
            """{"error": "Server error"}"""
        )

        val api = JsonPlaceholderApi(client)

        val exception = assertFailsWith<IllegalStateException> {
            api.getUser(1)
        }

        assertEquals("Failed to load user", exception.message)
    }

    @Test
    @Story("Get comments")
    @Description("Проверка успешного получения комментариев по postId")
    fun `getCommentsByPostId returns comments when data is correct`() = runTest {
        val client = createClient(
            HttpStatusCode.OK,
            """
            [
              {
                "postId": 1,
                "id": 1,
                "name": "Comment name",
                "email": "test@example.com",
                "body": "Comment body"
              }
            ]
            """.trimIndent()
        )

        val api = JsonPlaceholderApi(client)

        val result = api.getCommentsByPostId(1)

        assertEquals(1, result.size)
        assertEquals(1, result[0].postId)
        assertEquals(1, result[0].id)
        assertEquals("Comment name", result[0].name)
        assertEquals("test@example.com", result[0].email)
        assertEquals("Comment body", result[0].body)
    }

    @Test
    @Story("Get comments")
    @Description("Проверка ошибки при получении комментариев, если сервер вернул 400")
    fun `getCommentsByPostId throws exception when server returns error`() = runTest {
        val client = createClient(
            HttpStatusCode.BadRequest,
            """{"error": "Bad request"}"""
        )

        val api = JsonPlaceholderApi(client)

        val exception = assertFailsWith<IllegalStateException> {
            api.getCommentsByPostId(-1)
        }

        assertEquals("Failed to load comments", exception.message)
    }
}