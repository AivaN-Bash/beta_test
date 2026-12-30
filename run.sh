#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"

if ! command -v javac >/dev/null 2>&1; then
  echo "[ERROR] JDK 21+ (javac) is required to build and run The Ledger of Veyr." >&2
  exit 1
fi

mkdir -p out
find src/main/java -name "*.java" -print0 | xargs -0 javac -encoding UTF-8 -d out
exec java -Dsun.java2d.uiScale=1.0 -cp out main.Main
