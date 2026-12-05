package tech.auricvex.vexlock.core.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import tech.auricvex.vexlock.core.model.Post

@Entity(tableName = "posts")
data class PostEntity(
    @PrimaryKey val id: Int,
    val userId: Int,
    val title: String,
    val body: String,
) {
    fun toModel() = Post(userId = userId, id = id, title = title, body = body)
}

fun Post.toEntity() = PostEntity(id = id, userId = userId, title = title, body = body)
