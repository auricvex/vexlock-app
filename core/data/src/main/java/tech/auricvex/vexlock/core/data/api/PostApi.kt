package tech.auricvex.vexlock.core.data.api

import retrofit2.http.GET
import retrofit2.http.Path
import tech.auricvex.vexlock.core.model.Post

interface PostApi {
    @GET("posts")
    suspend fun getPosts(): List<Post>

    @GET("posts/{id}")
    suspend fun getPost(
        @Path("id") id: Int,
    ): Post
}
