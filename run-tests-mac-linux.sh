#!/usr/bin/env bash
set -euo pipefail

if ! command -v java >/dev/null 2>&1; then
  echo "Java is not installed. Install JDK 17 or newer first."
  exit 1
fi
if ! command -v mvn >/dev/null 2>&1; then
  echo "Maven is not installed. Install Maven 3.9 or newer first."
  exit 1
fi

mvn clean test "$@"
