package tech.auricvex.vexlock.sample

import androidx.test.ext.junit.runners.AndroidJUnit4
import tech.auricvex.vexlock.Formality
import tech.auricvex.vexlock.Greeter
import tech.auricvex.vexlock.greet
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Exercises the real FFI surface on device: Rust -> JNA -> Kotlin.
 * Runs on the x86_64 emulator; the arm64 .so cannot execute there, but
 * it is still built by `:library:assembleRelease`.
 */
@RunWith(AndroidJUnit4::class)
class GreetInstrumentedTest {
    @Test
    fun greetReturnsHelloMessage() {
        val greeting = greet("Ade")
        assertEquals("Hello, Ade!", greeting.message)
    }

    @Test
    fun greeterCountsGreetings() {
        val greeter = Greeter(Formality.Formal)
        greeter.greet("Ade")
        assertEquals(1, greeter.greetingsServed)
    }
}
