//! Typed errors returned by this library.
//!
//! Failures are modelled as types, never as panics or stringly-typed
//! errors: callers match on [`enum@GreetError`] and decide what to do. Add a variant
//! here — with a doc comment — whenever a public function gains a new
//! failure mode.

use thiserror::Error;

/// Errors that can occur when building a [`Greeting`](crate::Greeting).
#[derive(Debug, Clone, PartialEq, Eq, Error, uniffi::Error)]
pub enum GreetError {
    /// The supplied name was empty, or contained only whitespace, after
    /// trimming.
    #[error("name must not be empty")]
    EmptyName,
    /// The supplied name was longer than 100 characters after trimming.
    #[error("name is too long: {count} characters")]
    NameTooLong {
        /// The length of the supplied name, in characters.
        ///
        /// `u64`, not `usize`: `UniFFI` has no FFI mapping for the
        /// platform-sized `usize`, so error payloads must use
        /// fixed-width integers.
        count: u64,
    },
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn empty_name_displays_its_message() {
        assert_eq!(GreetError::EmptyName.to_string(), "name must not be empty");
    }

    #[test]
    fn too_long_name_displays_its_count() {
        assert_eq!(
            GreetError::NameTooLong { count: 101 }.to_string(),
            "name is too long: 101 characters"
        );
    }
}
