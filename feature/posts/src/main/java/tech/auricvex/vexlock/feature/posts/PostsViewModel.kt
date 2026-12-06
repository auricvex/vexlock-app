package tech.auricvex.vexlock.feature.posts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import tech.auricvex.vexlock.core.data.repository.PostRepository
import tech.auricvex.vexlock.core.model.Post
import javax.inject.Inject

/** How long a StateFlow stays alive after its last collector leaves. */
internal const val WHILE_SUBSCRIBED_TIMEOUT_MS = 5_000L

sealed interface PostsUiState {
    data object Loading : PostsUiState

    data class Success(
        val posts: List<Post>,
    ) : PostsUiState

    data class Error(
        val message: String,
    ) : PostsUiState
}

@HiltViewModel
class PostsViewModel
    @Inject
    constructor(
        private val repository: PostRepository,
    ) : ViewModel() {
        val uiState: StateFlow<PostsUiState> =
            repository
                .observePosts()
                .map<List<Post>, PostsUiState> { PostsUiState.Success(it) }
                .catch { emit(PostsUiState.Error(it.message ?: "Unknown error")) }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(WHILE_SUBSCRIBED_TIMEOUT_MS), PostsUiState.Loading)

        init {
            viewModelScope.launch {
                runCatching { repository.syncPosts() }
            }
        }
    }
