# vexlock-app — task runner.
#
# Rust side lives in the vexlock-core submodule (rust/vexlock-core): its
# own workspace, Cargo.lock, toolchain, clippy/deny configs. Every cargo
# recipe below runs there (cd rust/vexlock-core). Nightly rustfmt only
# (rustfmt.toml uses unstable options stable ignores), clippy levels in
# [workspace.lints] (plain `cargo clippy` is already a gate),
# `missing_docs = "deny"` + `RUSTDOCFLAGS="-D warnings"` make
# `cargo doc` a gate. Android side runs through the Gradle wrapper.
#
# Run `just setup` once after cloning (or after renaming).

nightly := "nightly"
locked := if env_var_or_default("CI", "") != "" { "--locked" } else { "" }

alias c := clippy
alias f := fmt
alias t := test

default:
    @just --list

# Install the toolchains and helpers this template needs.
setup *tools:
    #!/usr/bin/env bash
    set -euo pipefail
    # NB: .android_env overwrites PATH, so source it FIRST, then cargo.
    source "$HOME/.android_env" 2>/dev/null || true
    source "$HOME/.cargo/env" 2>/dev/null || true
    rustup toolchain install {{ nightly }} --profile minimal --component rustfmt
    rustup component add clippy --toolchain {{ nightly }} 2>/dev/null || true
    rustup target add aarch64-linux-android x86_64-linux-android
    cargo install cargo-ndk --version 4.1.2 --locked
    cargo install cargo-deny --locked
    cargo install cargo-audit --locked
    ./scripts/check-prereqs.sh
    echo "Setup done. Run 'just ci' to verify."

# ---- Rust ----

fmt:
    cd rust/vexlock-core && cargo +{{ nightly }} fmt --all

fmt-check:
    cd rust/vexlock-core && cargo +{{ nightly }} fmt --all --check

clippy:
    cd rust/vexlock-core && cargo clippy --workspace --all-targets --all-features {{ locked }}

clippy-fix:
    cd rust/vexlock-core && cargo clippy --workspace --all-targets --all-features --fix --allow-staged --allow-dirty {{ locked }}
    cd rust/vexlock-core && cargo clippy --workspace --all-targets --all-features {{ locked }}

check:
    cd rust/vexlock-core && cargo check --workspace --all-targets --all-features {{ locked }}

build *args:
    cd rust/vexlock-core && cargo build --workspace --all-features {{ locked }} {{ args }}

test *args:
    cd rust/vexlock-core && cargo test --workspace --all-targets --all-features {{ locked }} {{ args }}
    # `--all-targets` does not run doc tests; the doc examples are part
    # of the public API contract and must run too.
    cd rust/vexlock-core && cargo test --workspace --doc --all-features {{ locked }}

doc:
    cd rust/vexlock-core && RUSTDOCFLAGS="-D warnings" cargo doc --workspace --no-deps --all-features {{ locked }}

doc-open:
    cd rust/vexlock-core && RUSTDOCFLAGS="-D warnings" cargo doc --workspace --no-deps --all-features --open {{ locked }}

audit:
    cd rust/vexlock-core && cargo audit

licenses:
    cd rust/vexlock-core && cargo deny check licenses

# ---- Android / UniFFI ----

# Regenerate the Kotlin bindings from the just-built x86_64 .so.
bindings:
    ./gradlew :library:generateUniffiBindings

# Build the AAR and the app APK.
android-build:
    ./gradlew :library:assembleRelease :app:assembleDebug

# Unit tests, lint, detekt and ktlint on the hand-written Kotlin
# only. Unit tests are part of this recipe because spec §6.7
# requires testDebugUnitTest green (review fix 1); :core:model is a
# JVM module, so its unit tests run as :core:model:test.
android-check:
    ./gradlew :app:testDebugUnitTest :library:testDebugUnitTest :core:ui:testDebugUnitTest :core:data:testDebugUnitTest :feature:vault:testDebugUnitTest :feature:auth:testDebugUnitTest :feature:settings:testDebugUnitTest :feature:generator:testDebugUnitTest :core:model:test :library:lintRelease :app:lintDebug :core:ui:lintDebug :core:data:lintDebug :feature:vault:lintDebug :feature:auth:lintDebug :feature:settings:lintDebug :feature:generator:lintDebug :library:detekt :app:detekt :core:ui:detekt :core:data:detekt :feature:vault:detekt :feature:auth:detekt :feature:settings:detekt :feature:generator:detekt :library:ktlintCheck :app:ktlintCheck :core:model:ktlintCheck :core:ui:ktlintCheck :core:data:ktlintCheck :feature:vault:ktlintCheck :feature:auth:ktlintCheck :feature:settings:ktlintCheck :feature:generator:ktlintCheck

# Verify 16 KB page alignment on the release .so files.
check-16k:
    ./scripts/check-16k-alignment.sh library/build/jniLibs/arm64-v8a/libvexlock_core.so
    ./scripts/check-16k-alignment.sh library/build/jniLibs/x86_64/libvexlock_core.so

# ---- Combined ----

ci: fmt-check clippy test doc android-check android-build check-16k

fix: clippy-fix fmt

clean:
    cd rust/vexlock-core && cargo clean
    ./gradlew clean
    rm -f rustc-ice-*.txt

info:
    @echo "just: $(just --version)"
    @echo "cargo: $(cargo --version)"
    @echo "rustc: $(rustc --version)"
    @echo "cargo-ndk: $(cargo ndk --version)"
    @echo "ndk: $(ls "$ANDROID_HOME/ndk" 2>/dev/null || echo 'not installed')"
    @echo "targets: $(rustup target list --installed 2>/dev/null | tr '\n' ' ')"
