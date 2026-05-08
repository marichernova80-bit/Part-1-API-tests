package api

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.statement.HttpResponse
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

class JsonPlaceholderApi(
    private val client: HttpClient = HttpClient {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
            })
        }
    }
) {
    private val baseUrl = "https://jsonplaceholder.typicode.com"

    suspend fun getPost(id: Int): Post {
        val response: HttpResponse = client.get("$baseUrl/posts/$id")
        if (!response.status.isSuccess()) {
            throw IllegalStateException("Failed to load post")
        }
        return response.body()
    }

    suspend fun getUser(id: Int): User {
        val response: HttpResponse = client.get("$baseUrl/users/$id")
        if (!response.status.isSuccess()) {
            throw IllegalStateException("Failed to load user")
        }
        return response.body()
    }

    suspend fun getCommentsByPostId(postId: Int): List<Comment> {
        val response: HttpResponse = client.get("$baseUrl/comments?postId=$postId")
        if (!response.status.isSuccess()) {
            throw IllegalStateException("Failed to load comments")
        }
        return response.body()
    }
}