#!/usr/bin/env bash
# Debug APK: build dashboard, then Gradle (which bundles backend/upstream + dashboard/out).
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
"$ROOT/scripts/build_web.sh"
cd "$ROOT/android"
if [ -x ./gradlew ]; then ./gradlew assembleDebug; else gradle assembleDebug; fi
echo "APK: android/app/build/outputs/apk/debug/"
