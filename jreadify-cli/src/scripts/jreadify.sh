#!/usr/bin/env bash
set -euo pipefail
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
java --module-path "${SCRIPT_DIR}/libs" --module jreadify.cli/jreadify.cli.Main "$@"
