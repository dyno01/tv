#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
TMP=$(mktemp -d); trap 'rm -rf "$TMP"' EXIT
kotlinc checks/android/util/Base64.kt core/src/main/java/com/lumora/core/SecureWire.kt checks/WireCheck.kt -include-runtime -d "$TMP/wire.jar"
java -jar "$TMP/wire.jar"
