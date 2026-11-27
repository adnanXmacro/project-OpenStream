#!/usr/bin/env bash
# Builds the static dashboard into dashboard/out for the Android app.
set -euo pipefail
cd "$(dirname "$0")/../dashboard"
npm ci
NEXT_PUBLIC_API_BASE_URL="${NEXT_PUBLIC_API_BASE_URL:-http://127.0.0.1:8000}" npm run build
test -f out/index.html && echo "OK: dashboard/out ready"
