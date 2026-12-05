//! Integration tests for the public API, through the crate root only.

use android_uniffi_template::{Formality, GreetError, Greeter, greet};

#[test]
fn builds_a_greeting() {
    let greeting = greet("Ade".to_string()).expect("greeting builds");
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
fn display_shows_the_message() {
    let greeting = greet("Ade".to_string()).expect("greeting builds");
    assert_eq!(greeting.to_string(), "Hello, Ade!");
}

#[test]
fn greeter_serves_formal_greetings_and_counts_them() {
    let greeter = Greeter::new(Formality::Formal);
    let greeting = greeter.greet("Ade".to_string()).expect("greeting builds");
    assert_eq!(greeting.message(), "Good day, Ade.");
    assert_eq!(greeter.greetings_served(), 1);
}
