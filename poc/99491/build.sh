#!/bin/bash
# Build the S26 Ultra (SM-S948U, 6.12.69 android16-6) CVE-2026-99491 port.
#
# No module blobs are embedded in the binary. At run time the endgame
# extracts the selected KernelSU-family manager's own KO (matching this
# device's KMI) from that manager's ksud, so any manager works; the
# ko-syms table staged beside the binary is still required.
set -euo pipefail
HERE=$(cd "$(dirname "$0")" && pwd)
ROOT=$(cd "$HERE/../.." && pwd)
CC=${CC:-/opt/android-ndk-r27d/toolchains/llvm/prebuilt/linux-arm64/bin/aarch64-linux-android30-clang}
TMP=$(mktemp -d)
trap 'rm -rf "$TMP"' EXIT

CFLAGS=(-O2 -static -Wall -Wextra -Wno-unused-parameter -Wno-unused-function)
"$CC" "${CFLAGS[@]}" -c "$HERE/src/exp.c" -o "$TMP/exp.o"
"$CC" "${CFLAGS[@]}" -c "$HERE/src/hold.c" -o "$TMP/hold.o"
"$CC" "${CFLAGS[@]}" -c "$HERE/src/endgame_s26u.c" -o "$TMP/endgame.o"
"$CC" "${CFLAGS[@]}" -Dmain=ko_patch_cli -c "$HERE/native/ko_patch.c" -o "$TMP/ko_patch.o"
"$CC" -O2 -static -s -o "$HERE/s26u_99491" "$TMP/exp.o" "$TMP/hold.o" "$TMP/endgame.o" "$TMP/ko_patch.o"

ls -la "$HERE/s26u_99491"
sha256sum "$HERE/s26u_99491"
