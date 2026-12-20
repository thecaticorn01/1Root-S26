#!/bin/sh
# Build the CVE-2026-98260 root app APK with Gradle.
#
#   sh app/build_apk.sh
#
# The native payload is built first, then :app:assembleRelease packages it with
# the committed app/debug.keystore.  Override ANDROID_NDK_HOME or OUT if needed.
set -eu

APP=$(cd "$(dirname "$0")" && pwd)
ROOT=$(cd "$APP/.." && pwd)
NDK=${ANDROID_NDK_HOME:-${NDK:-/opt/android-ndk-r29}}
VER=$(grep -oP 'versionName\s*=\s*"\K[^"]+' "$APP/build.gradle.kts" | head -1)
VER=${VER:-0.0.0}
OUT=${OUT:-$APP/1Root-v${VER}.apk}

ANDROID_NDK_HOME=$NDK sh "$APP/native/build_native.sh"

cd "$ROOT"
./gradlew :app:assembleRelease --no-daemon

mkdir -p "$(dirname "$OUT")"
cp "$APP/build/outputs/apk/release/app-release.apk" "$OUT"
echo "APK: $OUT"
