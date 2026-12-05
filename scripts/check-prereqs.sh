#!/usr/bin/env bash
# Check the host has everything the template build needs.
# Run it after `just setup`, or any time the build complains about a
# missing tool. It only checks; it installs nothing.
set -uo pipefail

source "$HOME/.android_env" 2>/dev/null || true
source "$HOME/.cargo/env" 2>/dev/null || true

fail=0
ok() { echo "OK: $1"; }
bad() { echo "MISSING: $1" >&2; fail=1; }

command -v cargo >/dev/null && ok "cargo $(cargo --version | cut -d' ' -f2)" || bad "cargo (install Rust via rustup)"
command -v rustc >/dev/null && ok "rustc $(rustc --version | cut -d' ' -f2)" || bad "rustc"
command -v cargo-ndk >/dev/null && ok "cargo-ndk $(cargo ndk --version | cut -d' ' -f2)" || bad "cargo-ndk (cargo install cargo-ndk --version 4.1.2 --locked)"
command -v just >/dev/null && ok "just $(just --version | cut -d' ' -f2)" || bad "just (cargo install just --locked)"
command -v java >/dev/null && ok "java $(java -version 2>&1 | head -1)" || bad "java 17"
for target in aarch64-linux-android x86_64-linux-android; do
    rustup target list --installed 2>/dev/null | grep -qx "$target" \
        && ok "rust target $target" \
        || bad "rust target $target (rustup target add $target)"
done
ANDROID_HOME="${ANDROID_HOME:-$HOME/Android/Sdk}"
# NDK version pinned here; move together with the library convention
# plugin, gradle/libs.versions.toml, generate-bindings.sh, and the
# sdkmanager lines of the CI workflows.
if [ -d "$ANDROID_HOME/ndk/30.0.16248370" ]; then
    ok "NDK 30.0.16248370 at $ANDROID_HOME/ndk/30.0.16248370"
else
    bad "NDK 30.0.16248370 (android sdk install \"ndk;30.0.16248370\")"
fi

exit "$fail"
