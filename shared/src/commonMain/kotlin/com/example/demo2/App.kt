package com.example.demo2

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.demo2.ui.PlatformBackHandler
import com.example.demo2.ui.PostsViewModel
import com.example.demo2.ui.screens.HomeScreen
import com.example.demo2.ui.screens.PostDetailEmptyPlaceholder
import com.example.demo2.ui.screens.PostDetailScreen
import com.example.demo2.ui.theme.AppTheme

private val TWO_PANE_BREAKPOINT = 720.dp

@Composable
@Preview
fun App() {
    AppTheme {
        val viewModel: PostsViewModel = viewModel { PostsViewModel() }
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isExpanded = maxWidth >= TWO_PANE_BREAKPOINT

            if (isExpanded) {
                val listPaneWidth = (maxWidth * 0.36f).coerceIn(320.dp, 420.dp)
                Row(modifier = Modifier.fillMaxSize()) {
                    HomeScreen(
                        uiState = uiState,
                        showChevron = false,
                        onPostClick = viewModel::selectPost,
                        onRefresh = viewModel::refresh,
                        onDismissError = viewModel::dismissError,
                        modifier = Modifier
                            .width(listPaneWidth)
                            .fillMaxHeight(),
                    )

                    VerticalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant,
                    )

                    val selectedPost = uiState.selectedPost
                    if (selectedPost != null) {
                        PostDetailScreen(
                            post = selectedPost,
                            showBackButton = false,
                            onBack = viewModel::clearSelection,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                        )
                    } else {
                        PostDetailEmptyPlaceholder(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                        )
                    }
                }
            } else {
                PlatformBackHandler(
                    enabled = uiState.selectedPost != null,
                    onBack = viewModel::clearSelection,
                )

                AnimatedContent(
                    targetState = uiState.selectedPost,
                    transitionSpec = {
                        if (targetState != null) {
                            (slideInHorizontally { width -> width / 3 } + fadeIn())
                                .togetherWith(slideOutHorizontally { width -> -width / 4 } + fadeOut())
                        } else {
                            (slideInHorizontally { width -> -width / 4 } + fadeIn())
                                .togetherWith(slideOutHorizontally { width -> width / 3 } + fadeOut())
                        }
                    },
                    label = "home_detail_navigation",
                ) { selectedPost ->
                    if (selectedPost == null) {
                        HomeScreen(
                            uiState = uiState,
                            showChevron = true,
                            onPostClick = viewModel::selectPost,
                            onRefresh = viewModel::refresh,
                            onDismissError = viewModel::dismissError,
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        PostDetailScreen(
                            post = selectedPost,
                            showBackButton = true,
                            onBack = viewModel::clearSelection,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
            }
        }
    }
}
