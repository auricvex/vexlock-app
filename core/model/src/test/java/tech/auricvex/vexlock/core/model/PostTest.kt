package tech.auricvex.vexlock.core.model

import org.junit.Assert.assertEquals
import org.junit.Test

class PostTest {
    @Test
    fun post_holdsFields() {
        val post = Post(userId = 1, id = 1, title = "Hello", body = "World")
        assertEquals("Hello", post.title)
        assertEquals(1, post.id)
    }
}
