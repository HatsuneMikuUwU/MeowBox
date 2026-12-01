#!/usr/bin/env bash
# F-Droid prebuild hook: fetch geo assets and build native libcore.aar.
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
bash "$SCRIPT_DIR/assets.sh"
bash "$SCRIPT_DIR/core/build.sh" --init
