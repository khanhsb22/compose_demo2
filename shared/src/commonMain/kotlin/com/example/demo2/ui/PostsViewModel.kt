package com.example.demo2.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.demo2.data.PostApiService
import com.example.demo2.data.PostRepository
import com.example.demo2.data.PostRepositoryImpl
import com.example.demo2.model.Post
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PostsViewModel(
    private val repository: PostRepository = PostRepositoryImpl(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(PostsUiState())
    val uiState: StateFlow<PostsUiState> = _uiState.asStateFlow()

    private var fetchJob: Job? = null

    init {
        loadPosts(isRefresh = false)
    }

    fun loadPosts(isRefresh: Boolean = false) {
        if (fetchJob?.isActive == true) return

        fetchJob = viewModelScope.launch {
            _uiState.update { state ->
                if (isRefresh && state.posts.isNotEmpty()) {
                    state.copy(isRefreshing = true, errorMessage = null)
                } else {
                    state.copy(
                        isLoading = state.posts.isEmpty(),
                        isRefreshing = isRefresh && state.posts.isNotEmpty(),
                        errorMessage = null,
                    )
                }
            }

            repository.fetchPosts(limit = PostApiService.DEFAULT_POST_LIMIT)
                .onSuccess { fetchedPosts ->
                    _uiState.update { state ->
                        val refreshedSelection = state.selectedPost?.let { current ->
                            fetchedPosts.find { it.id == current.id } ?: current
                        }
                        state.copy(
                            posts = fetchedPosts,
                            isLoading = false,
                            isRefreshing = false,
                            errorMessage = null,
                            selectedPost = refreshedSelection,
                        )
                    }
                }
                .onFailure { throwable ->
                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            isRefreshing = false,
                            errorMessage = throwable.message?.takeIf { it.isNotBlank() }
                                ?: "Không thể tải danh sách bài viết. Vui lòng thử lại.",
                        )
                    }
                }
        }
    }

    fun refresh() {
        loadPosts(isRefresh = true)
    }

    fun selectPost(post: Post) {
        _uiState.update { it.copy(selectedPost = post) }
    }

    fun clearSelection() {
        _uiState.update { it.copy(selectedPost = null) }
    }

    fun dismissError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    override fun onCleared() {
        super.onCleared()
        repository.close()
    }
}
