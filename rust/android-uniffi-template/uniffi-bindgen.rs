//! Binary entry point for the `UniFFI` binding generator.
//!
//! Building this binary from the same `Cargo.lock` as the library makes
//! drift between the runtime and the generator impossible: the generated
//! Kotlin always matches the Rust it was generated from.

fn main() {
    uniffi::uniffi_bindgen_main();
}
