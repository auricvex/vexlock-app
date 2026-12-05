//! Greeting construction.
//!
//! One small, well-tested feature: build a [`Greeting`] from a name.
//! The free function [`greet`] is the casual path; [`Greeter`] is the
//! stateful version that remembers how many greetings it has served.

use std::fmt;
use std::sync::{Arc, Mutex, PoisonError};

use crate::GreetError;

/// A greeting addressed to a single person.
///
/// `UniFFI` exposes this as a Kotlin `data class`. The fields are public
/// because `UniFFI` records require public fields; the accessors below are
/// the Rust-side API.
#[derive(Debug, Clone, PartialEq, Eq, uniffi::Record)]
pub struct Greeting {
    /// The name the greeting is addressed to, with surrounding whitespace removed.
    pub name: String,
    /// The full greeting message, `Hello, {name}!` or `Good day, {name}.`.
    pub message: String,
}

impl Greeting {
    /// The name the greeting is addressed to, with surrounding whitespace removed.
    #[must_use]
    pub fn name(&self) -> &str {
        &self.name
    }

    /// The full greeting message.
    #[must_use]
    pub fn message(&self) -> &str {
        &self.message
    }
}

impl fmt::Display for Greeting {
    /// Formats the greeting as its message.
    fn fmt(&self, f: &mut fmt::Formatter<'_>) -> fmt::Result {
        f.write_str(&self.message)
    }
}

/// How formal a greeting should be.
#[derive(Debug, Clone, Copy, PartialEq, Eq, uniffi::Enum)]
pub enum Formality {
    /// Polite and formal: `Good day, {name}.`
    Formal,
    /// Friendly and casual: `Hello, {name}!`
    Casual,
}

/// A stateful greeter that remembers how many greetings it has served.
///
/// `UniFFI` exposes this as a Kotlin class. Instances are reference-counted
/// on the Rust side and freed by the Kotlin cleaner when dropped.
#[derive(Debug, uniffi::Object)]
pub struct Greeter {
    formality: Formality,
    greetings_served: Mutex<u32>,
}

#[uniffi::export]
impl Greeter {
    /// Create a greeter with the given formality.
    #[uniffi::constructor]
    pub fn new(formality: Formality) -> Arc<Self> {
        Arc::new(Self { formality, greetings_served: Mutex::new(0) })
    }

    /// Build a greeting for `name` with this greeter's formality, and
    /// count it as served.
    ///
    /// # Errors
    ///
    /// Returns [`GreetError::EmptyName`] when `name` is empty, or contains
    /// only whitespace, after trimming, and
    /// [`GreetError::NameTooLong`] when it is longer than 100 characters.
    // The owned String is consumed by the `UniFFI` FFI boundary.
    #[allow(clippy::needless_pass_by_value)]
    pub fn greet(&self, name: String) -> Result<Greeting, GreetError> {
        let greeting = greet_with(&name, self.formality)?;
        *self.greetings_served.lock().unwrap_or_else(PoisonError::into_inner) += 1;
        Ok(greeting)
    }

    /// How many greetings this greeter has served so far.
    pub fn greetings_served(&self) -> u32 {
        *self.greetings_served.lock().unwrap_or_else(PoisonError::into_inner)
    }
}

/// Build a casual greeting for `name`.
///
/// The name is trimmed first; the stored name is the trimmed input, and
/// the message is always `Hello, {name}!`.
///
/// # Errors
///
/// Returns [`GreetError::EmptyName`] when `name` is empty, or contains
/// only whitespace, after trimming, and [`GreetError::NameTooLong`]
/// when it is longer than 100 characters.
///
/// # Examples
///
/// ```
/// use android_uniffi_template::greet;
///
/// let greeting = greet("Ade".to_string())?;
/// assert_eq!(greeting.message(), "Hello, Ade!");
/// # Ok::<(), android_uniffi_template::GreetError>(())
/// ```
#[uniffi::export]
// The owned String is consumed by the `UniFFI` FFI boundary.
#[allow(clippy::needless_pass_by_value)]
pub fn greet(name: String) -> Result<Greeting, GreetError> {
    greet_with(&name, Formality::Casual)
}

fn greet_with(name: &str, formality: Formality) -> Result<Greeting, GreetError> {
    let trimmed = name.trim();
    if trimmed.is_empty() {
        return Err(GreetError::EmptyName);
    }
    let count = trimmed.chars().count();
    if count > 100 {
        return Err(GreetError::NameTooLong {
            // Widening only: u64 is at least as wide as usize on every
            // target, so this cast can never truncate.
            count: count as u64,
        });
    }
    let message = match formality {
        Formality::Formal => format!("Good day, {trimmed}."),
        Formality::Casual => format!("Hello, {trimmed}!"),
    };
    Ok(Greeting { name: trimmed.to_owned(), message })
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn builds_a_greeting() {
        let greeting = greet("Ade".to_string()).expect("greeting builds");
        assert_eq!(greeting.name(), "Ade");
        assert_eq!(greeting.message(), "Hello, Ade!");
    }

    #[test]
    fn trims_surrounding_whitespace() {
        let greeting = greet("  Ade  ".to_string()).expect("greeting builds");
        assert_eq!(greeting.name(), "Ade");
    }

    #[test]
    fn rejects_an_empty_name() {
        assert_eq!(greet(String::new()), Err(GreetError::EmptyName));
    }

    #[test]
    fn rejects_a_whitespace_only_name() {
        assert_eq!(greet("   ".to_string()), Err(GreetError::EmptyName));
    }

    #[test]
    fn rejects_a_name_over_100_characters() {
        let long_name = "a".repeat(101);
        assert_eq!(greet(long_name), Err(GreetError::NameTooLong { count: 101 }));
    }

    #[test]
    fn formal_greeter_uses_the_formal_message() {
        let greeter = Greeter::new(Formality::Formal);
        let greeting = greeter.greet("Ade".to_string()).expect("greeting builds");
        assert_eq!(greeting.message(), "Good day, Ade.");
        assert_eq!(greeter.greetings_served(), 1);
    }

    #[test]
    fn greeter_counts_every_greeting() {
        let greeter = Greeter::new(Formality::Casual);
        assert_eq!(greeter.greetings_served(), 0);
        let _ = greeter.greet("Ade".to_string());
        let _ = greeter.greet("Budi".to_string());
        assert_eq!(greeter.greetings_served(), 2);
    }
}
