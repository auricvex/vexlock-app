//! An Android library template with a Rust core exposed to Kotlin via
//! Mozilla `UniFFI`.
//!
//! The public API is intentionally small: [`greet`] builds a [`Greeting`]
//! from a name, [`Greeter`] is the stateful version of the same API, and
//! [`GreetError`] describes the ways that can fail. Replace this module
//! with your own API, keeping the shape: `lib.rs` is a facade that
//! re-exports the public surface, and the real code lives in one module
//! per feature.
//!
//! The Kotlin side never sees this API directly. `UniFFI` generates Kotlin
//! bindings from the `#[uniffi::export]` annotations; the Android library
//! module wraps those generated bindings in a hand-written facade (see
//! `library/`). The generated Kotlin is an implementation detail.
//!
//! # Example
//!
//! ```
//! use android_uniffi_template::greet;
//!
//! let greeting = greet("Ade".to_string())?;
//! assert_eq!(greeting.message(), "Hello, Ade!");
//! # Ok::<(), android_uniffi_template::GreetError>(())
//! ```

uniffi::setup_scaffolding!();

pub mod error;
pub mod greeting;

pub use error::GreetError;
pub use greeting::{Formality, Greeter, Greeting, greet};
