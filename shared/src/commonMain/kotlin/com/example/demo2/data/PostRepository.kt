package com.example.demo2.data

import com.example.demo2.model.Post
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

interface PostRepository {
    suspend fun fetchPosts(limit: Int = PostApiService.DEFAULT_POST_LIMIT): Result<List<Post>>
    fun close() {}
}

class PostRepositoryImpl(
    private val apiService: PostApiService = PostApiService(createHttpClient()),
    private val dispatcher: CoroutineDispatcher = ioDispatcher,
) : PostRepository {

    override suspend fun fetchPosts(limit: Int): Result<List<Post>> = withContext(dispatcher) {
        try {
            Result.success(apiService.getPosts(limit = limit))
        } catch (ce: CancellationException) {
            throw ce
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }

    override fun close() {
        apiService.close()
    }
}
