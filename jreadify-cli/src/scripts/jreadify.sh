#!/usr/bin/env bash
set -euo pipefail
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
java -cp "${SCRIPT_DIR}/libs/*" jreadify.cli.Main "$@"
