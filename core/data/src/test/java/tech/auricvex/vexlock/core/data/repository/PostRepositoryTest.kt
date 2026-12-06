package tech.auricvex.vexlock.core.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import tech.auricvex.vexlock.core.data.api.PostApi
import tech.auricvex.vexlock.core.data.db.PostDao
import tech.auricvex.vexlock.core.data.db.PostEntity
import tech.auricvex.vexlock.core.model.Post

class PostRepositoryTest {
    private val fakeDao =
        object : PostDao {
            private var posts = listOf(PostEntity(1, 1, "Hello", "World"))

            override fun observePosts(): Flow<List<PostEntity>> = flowOf(posts)

            override fun observePost(id: Int): Flow<PostEntity?> = flowOf(posts.firstOrNull { it.id == id })

            override suspend fun insertAll(posts: List<PostEntity>) {
                this.posts = posts
            }
        }
    private val fakeApi =
        object : PostApi {
            override suspend fun getPosts(): List<Post> = listOf(Post(1, 2, "From network", "Body"))

            override suspend fun getPost(id: Int): Post = Post(1, id, "One", "Body")
        }

    @Test
    fun observePosts_mapsEntitiesToModels() =
        runTest {
            val repo = PostRepository(fakeApi, fakeDao)
            assertEquals(
                "Hello",
                repo
                    .observePosts()
                    .first()
                    .first()
                    .title,
            )
        }

    @Test
    fun syncPosts_writesNetworkToDb() =
        runTest {
            val repo = PostRepository(fakeApi, fakeDao)
            repo.syncPosts()
            assertEquals(
                "From network",
                repo
                    .observePosts()
                    .first()
                    .first()
                    .title,
            )
        }
}
