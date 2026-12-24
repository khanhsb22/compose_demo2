package com.example.demo2.data

import com.example.demo2.model.Post
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

class PostApiService(
    private val httpClient: HttpClient,
) {
    suspend fun getPosts(limit: Int = DEFAULT_POST_LIMIT): List<Post> {
        val posts: List<Post> = httpClient.get(POSTS_URL) {
            parameter("_limit", limit)
        }.body()
        return posts.take(limit)
    }

    fun close() {
        httpClient.close()
    }

    companion object {
        const val POSTS_URL = "https://jsonplaceholder.typicode.com/posts"
        const val DEFAULT_POST_LIMIT = 50
    }
}
