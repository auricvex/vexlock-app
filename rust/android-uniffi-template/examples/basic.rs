//! Print a greeting built by the template library.
//!
//! Run with: `cargo run -p android-uniffi-template --example basic`

use android_uniffi_template::{Formality, Greeter, greet};

#[allow(clippy::print_stdout)]
fn main() -> Result<(), android_uniffi_template::GreetError> {
    let greeting = greet("Ade".to_string())?;
    println!("{greeting}");
    let greeter = Greeter::new(Formality::Formal);
    println!("{}", greeter.greet("Ade".to_string())?);
    println!("Greetings served: {}", greeter.greetings_served());
    Ok(())
}
