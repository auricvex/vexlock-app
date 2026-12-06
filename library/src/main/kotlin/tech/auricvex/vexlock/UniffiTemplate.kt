/**
 * Public API of the template library.
 *
 * This is a hand-written facade over the UniFFI-generated bindings in
 * `tech.auricvex.vexlock.internal`. The generated code is an
 * implementation detail: it is rewritten on every build, it is never
 * committed, and it must never leak into this package's public
 * signatures. When the Rust API changes, change this facade to match —
 * do not hand-edit generated code.
 *
 * The facade owns its types: a generated `Greeting` becomes a facade
 * `Greeting`, a generated `GreetException` becomes a facade
 * `GreetError`. That keeps the generated FFI layer replaceable (for
 * example by the experimental JNI bindgen) without changing callers.
 */
package tech.auricvex.vexlock

import tech.auricvex.vexlock.internal.Formality as UniffiFormality
import tech.auricvex.vexlock.internal.GreetException as UniffiGreetException
import tech.auricvex.vexlock.internal.Greeter as UniffiGreeter
import tech.auricvex.vexlock.internal.Greeting as UniffiGreeting
import tech.auricvex.vexlock.internal.greet as uniffiGreet

/** A greeting addressed to a single person. */
data class Greeting(
    val name: String,
    val message: String,
)

/** How formal a greeting should be. */
enum class Formality {
    Formal,
    Casual,
}

/** Errors that can occur when building a greeting. */
sealed class GreetError(
    message: String,
) : Exception(message) {
    /** The supplied name was empty, or contained only whitespace. */
    class EmptyName : GreetError("name must not be empty")

    /** The supplied name was longer than 100 characters. */
    class NameTooLong(
        val count: Long,
    ) : GreetError("name is too long: $count characters")
}

/**
 * Build a casual greeting for [name].
 *
 * The name is trimmed first; the message is always `Hello, {name}!`.
 *
 * @throws GreetError.EmptyName when [name] is empty, or contains only
 * whitespace, after trimming.
 * @throws GreetError.NameTooLong when [name] is longer than 100
 * characters.
 */
@Throws(GreetError::class)
fun greet(name: String): Greeting =
    try {
        uniffiGreet(name).toFacade()
    } catch (error: UniffiGreetException) {
        throw mapError(error)
    }

/** A stateful greeter that remembers how many greetings it has served. */
class Greeter(
    formality: Formality,
) : AutoCloseable {
    private val inner =
        UniffiGreeter(
            when (formality) {
                Formality.Formal -> UniffiFormality.FORMAL
                Formality.Casual -> UniffiFormality.CASUAL
            },
        )

    /**
     * Build a greeting for [name] with this greeter's formality, and
     * count it as served.
     *
     * @throws GreetError.EmptyName when [name] is empty, or contains
     * only whitespace, after trimming.
     * @throws GreetError.NameTooLong when [name] is longer than 100
     * characters.
     */
    @Throws(GreetError::class)
    fun greet(name: String): Greeting =
        try {
            inner.greet(name).toFacade()
        } catch (error: UniffiGreetException) {
            throw mapError(error)
        }

    /** How many greetings this greeter has served so far. */
    val greetingsServed: Int
        get() = inner.greetingsServed().toInt()

    /**
     * Release the underlying Rust object now, instead of waiting for
     * the cleaner. Calling [greet] after [close] fails.
     */
    override fun close() {
        inner.close()
    }
}

private fun UniffiGreeting.toFacade(): Greeting = Greeting(name = name, message = message)

private fun mapError(error: UniffiGreetException): GreetError =
    when (error) {
        is UniffiGreetException.EmptyName -> GreetError.EmptyName()
        is UniffiGreetException.NameTooLong -> GreetError.NameTooLong(count = error.count.toLong())
    }
