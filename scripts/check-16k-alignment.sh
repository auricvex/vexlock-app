#!/usr/bin/env bash
# Verify 16 KB page alignment on release .so files.
#
# Apps targeting Android 15 (API 35) and higher must support 16 KB
# memory page sizes, and NDK r28+ aligns LOAD segments to 16 KB by
# default. This script fails if any LOAD segment is not aligned to
# 2**14, so a regression (for example an NDK downgrade) is caught here
# instead of at Play release time.
#
# Usage: scripts/check-16k-alignment.sh <path-to-.so> [...]
set -euo pipefail

source "$HOME/.android_env" 2>/dev/null || true
ANDROID_HOME="${ANDROID_HOME:-$HOME/Android/Sdk}"
# Prefer llvm-readelf on PATH, else the NDK's copy. The prebuilt dir
# depends on the host OS/arch (linux-x86_64, darwin-arm64, ...).
case "$(uname -s)-$(uname -m)" in
    Linux-x86_64) PREBUILT="linux-x86_64" ;;
    Darwin-arm64) PREBUILT="darwin-arm64" ;;
    Darwin-x86_64) PREBUILT="darwin-x86_64" ;;
    Linux-aarch64) PREBUILT="linux-aarch64" ;;
    *) PREBUILT="linux-x86_64" ;;
esac
READELF="$(command -v llvm-readelf || ls -d "$ANDROID_HOME"/ndk/*/toolchains/llvm/prebuilt/"$PREBUILT"/bin/llvm-readelf 2>/dev/null | sort -V | tail -1)"
if [ -z "$READELF" ] || [ ! -x "$READELF" ]; then
    echo "error: llvm-readelf not found on PATH or under $ANDROID_HOME/ndk" >&2
    exit 1
fi

if [ "$#" -eq 0 ]; then
    echo "usage: $0 <path-to-.so> [...]" >&2
    exit 1
fi

fail=0
for so in "$@"; do
    if [ ! -f "$so" ]; then
        echo "FAIL: $so does not exist (build the release .so first)" >&2
        fail=1
        continue
    fi
    # Numeric test: any alignment >= 16 KB that is a multiple of 16 KB
    # is fine (0x8000, 0x10000, ...), not just exactly 0x4000.
    bad="$("$READELF" -lW "$so" | awk '$1 == "LOAD" && strtonum($NF) % 0x4000 != 0 { print $NF }')"
    if [ -n "$bad" ]; then
        echo "FAIL: $so has LOAD segments not aligned to 16 KB: $bad" >&2
        fail=1
    else
        echo "OK: $so is 16 KB aligned"
    fi
done
exit "$fail"
