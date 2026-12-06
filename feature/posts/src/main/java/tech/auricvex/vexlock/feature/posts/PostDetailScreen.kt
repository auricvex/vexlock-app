package tech.auricvex.vexlock.feature.posts

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

// @Composable functions use PascalCase by Compose convention; ktlint 1.5
// function-naming flags them, so this one is suppressed, not renamed.
@Suppress("ktlint:standard:function-naming")
@Composable
fun PostDetailScreen(viewModel: PostDetailViewModel = hiltViewModel()) {
    val post by viewModel.post.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text(post?.title ?: "Loading\u2026", style = MaterialTheme.typography.headlineSmall)
        Text(post?.body ?: "", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(top = 8.dp))
    }
}
