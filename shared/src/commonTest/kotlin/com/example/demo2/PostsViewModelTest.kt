package com.example.demo2

import com.example.demo2.data.PostApiService
import com.example.demo2.data.PostRepository
import com.example.demo2.data.createHttpClient
import com.example.demo2.model.Post
import com.example.demo2.ui.PostsViewModel
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class PostsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun apiServiceRequestsLimitAndParsesAtMost50Posts() = runTest {
        val samplePosts = (1..60).map { id ->
            Post(userId = (id % 10) + 1, id = id, title = "title $id", body = "body $id")
        }
        var capturedLimit: String? = null
        var capturedPath: String? = null

        val mockEngine = MockEngine { request ->
            capturedPath = request.url.encodedPath
            capturedLimit = request.url.parameters["_limit"]
            respond(
                content = Json.encodeToString(samplePosts),
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }

        val service = PostApiService(createHttpClient(mockEngine))
        val posts = service.getPosts()
        service.close()

        assertEquals("/posts", capturedPath)
        assertEquals("50", capturedLimit)
        assertEquals(50, posts.size)
        assertEquals(1, posts.first().id)
        assertEquals(50, posts.last().id)
    }

    @Test
    fun viewModelLoadsPostsAndHandlesSelection() = runTest {
        val fakePosts = listOf(
            Post(userId = 1, id = 1, title = "first post", body = "first body"),
            Post(userId = 2, id = 2, title = "second post", body = "second body"),
        )
        val repository = FakePostRepository(Result.success(fakePosts))
        val viewModel = PostsViewModel(repository)

        advanceUntilIdle()

        val loadedState = viewModel.uiState.value
        assertFalse(loadedState.isLoading)
        assertFalse(loadedState.isRefreshing)
        assertNull(loadedState.errorMessage)
        assertEquals(fakePosts, loadedState.posts)

        viewModel.selectPost(fakePosts[1])
        assertEquals(fakePosts[1], viewModel.uiState.value.selectedPost)

        viewModel.clearSelection()
        assertNull(viewModel.uiState.value.selectedPost)
    }

    @Test
    fun viewModelRefreshFailureKeepsExistingPosts() = runTest {
        val fakePosts = listOf(
            Post(userId = 1, id = 1, title = "cached post", body = "cached body"),
        )
        val repository = FakePostRepository(Result.success(fakePosts))
        val viewModel = PostsViewModel(repository)

        advanceUntilIdle()
        assertEquals(fakePosts, viewModel.uiState.value.posts)

        repository.nextResult = Result.failure(RuntimeException("Network down"))
        viewModel.refresh()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(fakePosts, state.posts)
        assertFalse(state.isRefreshing)
        assertEquals("Network down", state.errorMessage)
    }

    @Test
    fun viewModelInitialErrorShowsErrorState() = runTest {
        val repository = FakePostRepository(Result.failure(RuntimeException("Timeout")))
        val viewModel = PostsViewModel(repository)

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.posts.isEmpty())
        assertFalse(state.isLoading)
        assertNotNull(state.errorMessage)
        assertEquals("Timeout", state.errorMessage)
    }

    private class FakePostRepository(
        var nextResult: Result<List<Post>>,
    ) : PostRepository {
        override suspend fun fetchPosts(limit: Int): Result<List<Post>> = nextResult
    }
}
