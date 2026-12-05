# Consumer ProGuard rules for the template library.
#
# The library ships no rules of its own. The generated UniFFI Kotlin is
# referenced from the hand-written facade, so R8 keeps it; JNA loads the
# .so itself. Add a rule here only when the library gains code R8 must
# keep (for example a class instantiated reflectively).
