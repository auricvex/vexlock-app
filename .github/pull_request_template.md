## What changed

## Checklist

- [ ] `just ci` passes (fmt, clippy, Rust tests, doc, lint, detekt, ktlint, assemble, 16K check)
- [ ] `just licenses` passes
- [ ] No `.rs` file is over 350 code lines; library shape holds
- [ ] No `unwrap` / `expect` / `panic!` / `println!` in production Rust code
- [ ] Docs updated; doc examples run, never `ignore`
- [ ] `CHANGELOG.md` updated
- [ ] Bindings regenerated from the same UniFFI version (Cargo.lock) when the Rust API changed — never hand-edit generated Kotlin
- [ ] 16K alignment check passes when the native build changed
- [ ] Emulator smoke test run when the FFI surface changed (`:app:connectedDebugAndroidTest`; `:core:data:connectedDebugAndroidTest` for the Room plaintext check)
