package tech.auricvex.vexlock.feature.posts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import tech.auricvex.vexlock.core.model.Post

// @Composable functions use PascalCase by Compose convention; ktlint 1.5
// function-naming flags them, so this one is suppressed, not renamed.
@Suppress("ktlint:standard:function-naming")
@Composable
fun PostsScreen(
    onPostClick: (Int) -> Unit,
    viewModel: PostsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    PostsScreenContent(uiState = uiState, onPostClick = onPostClick)
}

// @Composable functions use PascalCase by Compose convention; ktlint 1.5
// function-naming flags them, so this one is suppressed, not renamed.
@Suppress("ktlint:standard:function-naming")
@Composable
fun PostsScreenContent(
    uiState: PostsUiState,
    onPostClick: (Int) -> Unit,
) {
    when (uiState) {
        PostsUiState.Loading ->
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        is PostsUiState.Error ->
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(uiState.message, style = MaterialTheme.typography.bodyLarge)
            }
        is PostsUiState.Success ->
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(uiState.posts, key = { it.id }) { post ->
                    PostRow(post = post, onClick = { onPostClick(post.id) })
                }
            }
    }
}

// @Composable functions use PascalCase by Compose convention; ktlint 1.5
// function-naming flags them, so this one is suppressed, not renamed.
@Suppress("ktlint:standard:function-naming")
@Composable
private fun PostRow(
    post: Post,
    onClick: () -> Unit,
) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        Column(Modifier.padding(16.dp)) {
            Text(post.title, style = MaterialTheme.typography.titleMedium)
            Text(post.body, style = MaterialTheme.typography.bodyMedium, maxLines = 2)
        }
    }
}
