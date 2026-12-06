package tech.auricvex.vexlock.core.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import tech.auricvex.vexlock.core.data.api.PostApi
import tech.auricvex.vexlock.core.data.db.PostDao
import tech.auricvex.vexlock.core.data.db.toEntity
import tech.auricvex.vexlock.core.model.Post
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PostRepository
    @Inject
    constructor(
        private val api: PostApi,
        private val dao: PostDao,
    ) {
        fun observePosts(): Flow<List<Post>> = dao.observePosts().map { entities -> entities.map { it.toModel() } }

        fun observePost(id: Int): Flow<Post?> = dao.observePost(id).map { it?.toModel() }

        suspend fun syncPosts() {
            val posts = api.getPosts()
            dao.insertAll(posts.map { it.toEntity() })
        }

        suspend fun syncPost(id: Int): Post {
            val post = api.getPost(id)
            dao.insertAll(listOf(post.toEntity()))
            return post
        }
    }
