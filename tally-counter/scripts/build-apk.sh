#!/usr/bin/env bash
set -euo pipefail

if ! command -v gradle >/dev/null 2>&1; then
  echo "Gradle 8.9+ est requis. Installe Gradle puis relance ce script." >&2
  exit 1
fi

gradle --no-daemon assembleDebug
printf '\nAPK créé : %s\n' "$(pwd)/app/build/outputs/apk/debug/app-debug.apk"
