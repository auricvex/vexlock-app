package tech.auricvex.vexlock.feature.posts

import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import tech.auricvex.vexlock.core.data.repository.PostRepository
import tech.auricvex.vexlock.core.model.Post

@OptIn(ExperimentalCoroutinesApi::class)
class PostsViewModelTest {
    private val testDispatcher = StandardTestDispatcher()

    @Before fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun success_emitsPosts() =
        runTest {
            val posts = listOf(Post(1, 1, "Hello", "World"))
            val repo: PostRepository = mockk()
            coEvery { repo.observePosts() } returns flowOf(posts)
            coEvery { repo.syncPosts() } returns Unit
            val vm = PostsViewModel(repo)
            val job = backgroundScope.launch { vm.uiState.collect {} }
            testDispatcher.scheduler.advanceUntilIdle()
            assertTrue(vm.uiState.value is PostsUiState.Success)
            job.cancel()
        }
}
