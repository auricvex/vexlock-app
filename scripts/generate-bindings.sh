#!/usr/bin/env bash
# Regenerate the Kotlin bindings without Gradle (debugging aid).
#
# The Gradle task :library:generateUniffiBindings is the normal path and
# is what CI runs. This script does the same two steps by hand.
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
source "$HOME/.android_env" 2>/dev/null || true
source "$HOME/.cargo/env" 2>/dev/null || true
ANDROID_HOME="${ANDROID_HOME:-$HOME/Android/Sdk}"
export ANDROID_HOME
# NDK version pinned here; move together with the library
# convention plugin, gradle/libs.versions.toml, check-prereqs.sh,
# and the sdkmanager lines of the CI workflows.
export ANDROID_NDK_HOME="${ANDROID_NDK_HOME:-$ANDROID_HOME/ndk/30.0.16248370}"
# The bindgen input must be unstripped: UniFFI library-mode generation
# reads its interface metadata out of the .so.
export CARGO_PROFILE_RELEASE_STRIP=false

cd "$ROOT/rust/vexlock-core"
cargo ndk -t arm64-v8a -t x86_64 -P 24 -o "$ROOT/library/build/jniLibs" \
    build -p vexlock-core --release --locked
cargo run --release --locked -p vexlock-core --bin uniffi-bindgen -- generate \
    --library "$ROOT/library/build/jniLibs/x86_64/libvexlock_core.so" \
    --language kotlin \
    --no-format \
    --out-dir "$ROOT/library/build/generated/uniffi"
echo "Bindings written to library/build/generated/uniffi"
